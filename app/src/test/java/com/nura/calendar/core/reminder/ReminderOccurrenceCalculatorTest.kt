package com.nura.calendar.core.reminder

import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ReminderOccurrenceCalculatorTest {

    private val tehranZone = ZoneId.of("Asia/Tehran")

    @Test
    fun `shamsi monthly repeat clamps day 31 to 30 and 29 in shorter months`() {
        val reminder = Reminder(
            id = 1L,
            title = "Pay rent",
            shamsiYear = 1405,
            shamsiMonth = 6,
            shamsiDay = 31, // 31 Shahrivar 1405
            hour = 9,
            minute = 0,
            repeat = ReminderRepeat.SHAMSI_MONTHLY,
            color = ReminderColor.GREEN
        )

        // Before anchor -> false
        assertFalse(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1405, 5, 31)))

        // Anchor 31 Shahrivar -> true
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1405, 6, 31)))

        // Mehr (30 days) -> clamps to 30 Mehr
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1405, 7, 30)))
        assertFalse(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1405, 7, 29)))

        // Esfand 1405 (29 days, common year) -> clamps to 29 Esfand
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1405, 12, 29)))

        // Farvardin 1406 (31 days) -> returns to 31 Farvardin without drift
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1406, 1, 31)))
        assertFalse(ReminderOccurrenceCalculator.occursOnDate(reminder, ShamsiDate(1406, 1, 30)))
    }

    @Test
    fun `shamsi yearly repeat clamps Esfand 30 of leap year 1403 to Esfand 29 in non-leap years`() {
        val yearlyLeapReminder = Reminder(
            id = 2L,
            title = "Year-end review",
            shamsiYear = 1403,
            shamsiMonth = 12,
            shamsiDay = 30,
            hour = 18,
            minute = 0,
            repeat = ReminderRepeat.SHAMSI_YEARLY
        )

        assertTrue(ReminderOccurrenceCalculator.occursOnDate(yearlyLeapReminder, ShamsiDate(1403, 12, 30)))
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(yearlyLeapReminder, ShamsiDate(1404, 12, 29)))
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(yearlyLeapReminder, ShamsiDate(1405, 12, 29)))
        assertTrue(ReminderOccurrenceCalculator.occursOnDate(yearlyLeapReminder, ShamsiDate(1408, 12, 30)))
        assertFalse(ReminderOccurrenceCalculator.occursOnDate(yearlyLeapReminder, ShamsiDate(1408, 12, 29)))
    }

    @Test
    fun `computeNextAlarm respects alert offset snooze and Done completion`() {
        val anchorDate = ShamsiDate(1405, 9, 19)
        val reminder = Reminder(
            id = 10L,
            title = "Team Sync",
            shamsiYear = 1405,
            shamsiMonth = 9,
            shamsiDay = 19,
            hour = 16,
            minute = 30,
            alertOffset = AlertOffset.MINUTES_15,
            repeat = ReminderRepeat.WEEKLY
        )

        val morningMillis = anchorDate.toLocalDate()
            .atTime(10, 0)
            .atZone(tehranZone)
            .toInstant()
            .toEpochMilli()

        val expectedTrigger = anchorDate.toLocalDate()
            .atTime(16, 15)
            .atZone(tehranZone)
            .toInstant()
            .toEpochMilli()

        val next = ReminderOccurrenceCalculator.computeNextAlarm(reminder, morningMillis, tehranZone)
        assertNotNull(next)
        assertEquals(expectedTrigger, next!!.triggerAtEpochMillis)
        assertEquals(anchorDate, next.occurrenceDate)
        assertFalse(next.isSnooze)

        // Snoozed overrides regular trigger
        val snoozeTarget = morningMillis + 600_000L
        val snoozed = reminder.copy(snoozedUntilEpochMillis = snoozeTarget)
        val snoozeAlarm = ReminderOccurrenceCalculator.computeNextAlarm(snoozed, morningMillis, tehranZone)
        assertNotNull(snoozeAlarm)
        assertTrue(snoozeAlarm!!.isSnooze)
        assertEquals(snoozeTarget, snoozeAlarm.triggerAtEpochMillis)

        // Marking this occurrence Done advances weekly repeat to 1405-09-26
        val doneCurrent = reminder.copy(lastCompletedOccurrenceEpochDay = anchorDate.toEpochDay())
        val afterDone = ReminderOccurrenceCalculator.computeNextAlarm(doneCurrent, morningMillis, tehranZone)
        assertNotNull(afterDone)
        assertEquals(ShamsiDate(1405, 9, 26), afterDone!!.occurrenceDate)

        // Completed one-off reminder has no next alarm
        val oneOffDone = reminder.copy(repeat = ReminderRepeat.NONE, isCompleted = true)
        assertNull(ReminderOccurrenceCalculator.computeNextAlarm(oneOffDone, morningMillis, tehranZone))
    }
}
