package com.nura.calendar.core.reminder

import com.nura.calendar.core.calendar.ShamsiCalendar
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderRepeat
import java.time.Instant
import java.time.ZoneId

data class ScheduledAlarmInfo(
    val reminderId: Long,
    val triggerAtEpochMillis: Long,
    val occurrenceDate: ShamsiDate,
    val isSnooze: Boolean
)

object ReminderOccurrenceCalculator {

    /**
     * Checks whether [reminder] occurs on [targetDate], clamping days 30/31 for Shamsi
     * monthly and yearly repeats to the target month's last day.
     */
    fun occursOnDate(reminder: Reminder, targetDate: ShamsiDate): Boolean {
        val anchor = reminder.anchorShamsiDate
        if (targetDate < anchor) return false

        return when (reminder.repeat) {
            ReminderRepeat.NONE -> targetDate == anchor
            ReminderRepeat.DAILY -> true
            ReminderRepeat.WEEKLY -> {
                val deltaDays = targetDate.toEpochDay() - anchor.toEpochDay()
                deltaDays >= 0L && (deltaDays % 7L == 0L)
            }
            ReminderRepeat.SHAMSI_MONTHLY -> {
                val expectedDay = reminder.shamsiDay.coerceAtMost(
                    ShamsiCalendar.daysInMonth(targetDate.year, targetDate.month)
                )
                targetDate.day == expectedDay
            }
            ReminderRepeat.SHAMSI_YEARLY -> {
                if (targetDate.month != reminder.shamsiMonth) {
                    false
                } else {
                    val expectedDay = reminder.shamsiDay.coerceAtMost(
                        ShamsiCalendar.daysInMonth(targetDate.year, targetDate.month)
                    )
                    targetDate.day == expectedDay
                }
            }
        }
    }

    /**
     * Generates all occurrence dates of [reminder] within the inclusive range [startDate]..[endDate].
     */
    fun occurrencesInRange(
        reminder: Reminder,
        startDate: ShamsiDate,
        endDate: ShamsiDate
    ): List<ShamsiDate> {
        if (endDate < startDate) return emptyList()
        val anchor = reminder.anchorShamsiDate
        if (endDate < anchor) return emptyList()

        return when (reminder.repeat) {
            ReminderRepeat.NONE -> {
                if (anchor in startDate..endDate) listOf(anchor) else emptyList()
            }
            ReminderRepeat.DAILY -> {
                val fromEpoch = maxOf(startDate.toEpochDay(), anchor.toEpochDay())
                val toEpoch = endDate.toEpochDay()
                (fromEpoch..toEpoch).map { ShamsiDate.fromEpochDay(it) }
            }
            ReminderRepeat.WEEKLY -> {
                val anchorEpoch = anchor.toEpochDay()
                val startEpoch = maxOf(startDate.toEpochDay(), anchorEpoch)
                val remainder = (startEpoch - anchorEpoch) % 7L
                val firstMatch = if (remainder == 0L) startEpoch else startEpoch + (7L - remainder)
                val toEpoch = endDate.toEpochDay()
                val result = mutableListOf<ShamsiDate>()
                var current = firstMatch
                while (current <= toEpoch) {
                    result.add(ShamsiDate.fromEpochDay(current))
                    current += 7L
                }
                result
            }
            ReminderRepeat.SHAMSI_MONTHLY -> {
                val startYm = maxOf(startDate.yearMonth, anchor.yearMonth)
                val endYm = endDate.yearMonth
                val count = startYm.monthsUntil(endYm)
                val result = mutableListOf<ShamsiDate>()
                for (offset in 0..count) {
                    val ym = startYm.plusMonths(offset)
                    val candidate = ym.atDayClamped(reminder.shamsiDay)
                    if (candidate >= anchor && candidate in startDate..endDate) {
                        result.add(candidate)
                    }
                }
                result
            }
            ReminderRepeat.SHAMSI_YEARLY -> {
                val fromYear = maxOf(startDate.year, anchor.year)
                val toYear = endDate.year
                val result = mutableListOf<ShamsiDate>()
                for (year in fromYear..toYear) {
                    val candidate = ShamsiCalendar.addYearsClamped(anchor, year - anchor.year)
                    if (candidate >= anchor && candidate in startDate..endDate) {
                        result.add(candidate)
                    }
                }
                result
            }
        }
    }

    /**
     * Computes the next exact alarm timestamp for [reminder] relative to [nowEpochMillis].
     */
    fun computeNextAlarm(
        reminder: Reminder,
        nowEpochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): ScheduledAlarmInfo? {
        if (reminder.repeat == ReminderRepeat.NONE && reminder.isCompleted) {
            return null
        }

        val snoozed = reminder.snoozedUntilEpochMillis
        if (snoozed != null && snoozed > nowEpochMillis) {
            val snoozeDate = ShamsiDate.fromLocalDate(
                Instant.ofEpochMilli(snoozed).atZone(zoneId).toLocalDate()
            )
            return ScheduledAlarmInfo(
                reminderId = reminder.id,
                triggerAtEpochMillis = snoozed,
                occurrenceDate = snoozeDate,
                isSnooze = true
            )
        }

        if (!reminder.alertOffset.isEnabled) {
            return null
        }

        val nowShamsi = ShamsiDate.fromLocalDate(
            Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId).toLocalDate()
        )
        // Look back 2 days in case alertOffset is 1 day before an upcoming tomorrow event
        val searchStart = maxOf(reminder.anchorShamsiDate, nowShamsi.plusDays(-2))
        val searchEnd = ShamsiCalendar.addYearsClamped(maxOf(reminder.anchorShamsiDate, nowShamsi), 6)

        val candidates = occurrencesInRange(reminder, searchStart, searchEnd)
        val offsetMillis = reminder.alertOffset.minutesBefore * 60_000L

        for (occDate in candidates) {
            val occEpochDay = occDate.toEpochDay()
            if (reminder.lastCompletedOccurrenceEpochDay != null &&
                occEpochDay <= reminder.lastCompletedOccurrenceEpochDay
            ) {
                continue
            }

            val eventMillis = occDate.toLocalDate()
                .atTime(reminder.hour, reminder.minute)
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()

            val triggerMillis = eventMillis - offsetMillis
            val alreadyFiredThisOccurrence = reminder.lastFiredOccurrenceEpochDay == occEpochDay

            when {
                triggerMillis > nowEpochMillis -> {
                    return ScheduledAlarmInfo(
                        reminderId = reminder.id,
                        triggerAtEpochMillis = triggerMillis,
                        occurrenceDate = occDate,
                        isSnooze = false
                    )
                }
                // Alert offset window already started, but event itself hasn't passed and hasn't fired yet
                !alreadyFiredThisOccurrence && eventMillis > nowEpochMillis -> {
                    return ScheduledAlarmInfo(
                        reminderId = reminder.id,
                        triggerAtEpochMillis = nowEpochMillis + 1_500L,
                        occurrenceDate = occDate,
                        isSnooze = false
                    )
                }
            }
        }
        return null
    }
}
