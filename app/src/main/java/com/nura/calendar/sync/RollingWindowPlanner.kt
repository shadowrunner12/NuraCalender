package com.nura.calendar.sync

import com.nura.calendar.core.calendar.ShamsiCalendar
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.core.reminder.ReminderOccurrenceCalculator
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderRepeat
import java.time.ZoneId

data class PlannedProviderEvent(
    val windowIndex: Int,
    val occurrenceDate: ShamsiDate,
    val startEpochMillis: Long,
    val endEpochMillis: Long?,
    val rrule: String?,
    val duration: String?,
    val title: String,
    val description: String,
    val location: String
)

object RollingWindowPlanner {

    private const val DEFAULT_DURATION_MILLIS = 30 * 60 * 1_000L
    private const val MONTHLY_WINDOW_AHEAD_MONTHS = 24
    private const val YEARLY_WINDOW_AHEAD_YEARS = 5

    /**
     * Maps a Nura [Reminder] into one or more [PlannedProviderEvent] instances for Android's
     * Gregorian-based CalendarContract:
     * - NONE: 1 non-recurring event
     * - DAILY / WEEKLY: 1 recurring event with RFC 5545 RRULE + PT30M duration
     * - SHAMSI_MONTHLY / SHAMSI_YEARLY: Individual events expanded across a rolling window,
     *   clamping days 30/31 to the month's last day so Shamsi dates never drift in Gregorian calendars.
     */
    fun planProviderEvents(
        reminder: Reminder,
        referenceToday: ShamsiDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<PlannedProviderEvent> {
        val cleanTitle = reminder.title.trim()
        val cleanDesc = reminder.description.trim()
        val cleanLocation = reminder.location.trim()

        fun startMillisFor(date: ShamsiDate): Long =
            date.toLocalDate()
                .atTime(reminder.hour, reminder.minute)
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()

        return when (reminder.repeat) {
            ReminderRepeat.NONE -> {
                val anchor = reminder.anchorShamsiDate
                val start = startMillisFor(anchor)
                listOf(
                    PlannedProviderEvent(
                        windowIndex = 0,
                        occurrenceDate = anchor,
                        startEpochMillis = start,
                        endEpochMillis = start + DEFAULT_DURATION_MILLIS,
                        rrule = null,
                        duration = null,
                        title = cleanTitle,
                        description = cleanDesc,
                        location = cleanLocation
                    )
                )
            }

            ReminderRepeat.DAILY -> {
                val anchor = reminder.anchorShamsiDate
                val start = startMillisFor(anchor)
                listOf(
                    PlannedProviderEvent(
                        windowIndex = 0,
                        occurrenceDate = anchor,
                        startEpochMillis = start,
                        endEpochMillis = null,
                        rrule = "FREQ=DAILY",
                        duration = "PT30M",
                        title = cleanTitle,
                        description = cleanDesc,
                        location = cleanLocation
                    )
                )
            }

            ReminderRepeat.WEEKLY -> {
                val anchor = reminder.anchorShamsiDate
                val start = startMillisFor(anchor)
                listOf(
                    PlannedProviderEvent(
                        windowIndex = 0,
                        occurrenceDate = anchor,
                        startEpochMillis = start,
                        endEpochMillis = null,
                        rrule = "FREQ=WEEKLY",
                        duration = "PT30M",
                        title = cleanTitle,
                        description = cleanDesc,
                        location = cleanLocation
                    )
                )
            }

            ReminderRepeat.SHAMSI_MONTHLY -> {
                val windowStart = maxOf(
                    reminder.anchorShamsiDate,
                    ShamsiCalendar.addMonthsClamped(referenceToday, -1).copy(day = 1)
                )
                val windowEnd = ShamsiCalendar.addMonthsClamped(
                    maxOf(referenceToday, reminder.anchorShamsiDate),
                    MONTHLY_WINDOW_AHEAD_MONTHS
                )
                val occurrences = ReminderOccurrenceCalculator.occurrencesInRange(
                    reminder = reminder,
                    startDate = windowStart,
                    endDate = windowEnd
                )
                occurrences.mapIndexed { idx, occDate ->
                    val start = startMillisFor(occDate)
                    PlannedProviderEvent(
                        windowIndex = idx,
                        occurrenceDate = occDate,
                        startEpochMillis = start,
                        endEpochMillis = start + DEFAULT_DURATION_MILLIS,
                        rrule = null,
                        duration = null,
                        title = cleanTitle,
                        description = cleanDesc,
                        location = cleanLocation
                    )
                }
            }

            ReminderRepeat.SHAMSI_YEARLY -> {
                val windowStart = maxOf(
                    reminder.anchorShamsiDate,
                    ShamsiDate(referenceToday.year, 1, 1)
                )
                val windowEnd = ShamsiCalendar.addYearsClamped(
                    maxOf(referenceToday, reminder.anchorShamsiDate),
                    YEARLY_WINDOW_AHEAD_YEARS
                )
                val occurrences = ReminderOccurrenceCalculator.occurrencesInRange(
                    reminder = reminder,
                    startDate = windowStart,
                    endDate = windowEnd
                )
                occurrences.mapIndexed { idx, occDate ->
                    val start = startMillisFor(occDate)
                    PlannedProviderEvent(
                        windowIndex = idx,
                        occurrenceDate = occDate,
                        startEpochMillis = start,
                        endEpochMillis = start + DEFAULT_DURATION_MILLIS,
                        rrule = null,
                        duration = null,
                        title = cleanTitle,
                        description = cleanDesc,
                        location = cleanLocation
                    )
                }
            }
        }
    }

    fun parseProviderRrule(rrule: String?): ReminderRepeat {
        if (rrule.isNullOrBlank()) return ReminderRepeat.NONE
        val upper = rrule.uppercase()
        return when {
            upper.contains("FREQ=DAILY") && !upper.contains("INTERVAL=") -> ReminderRepeat.DAILY
            upper.contains("FREQ=WEEKLY") && !upper.contains("INTERVAL=") -> ReminderRepeat.WEEKLY
            else -> ReminderRepeat.NONE
        }
    }
}
