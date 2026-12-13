package com.nura.calendar.sync

import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderRepeat
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class RollingWindowAndMigrationTest {

    private val tehranZone = ZoneId.of("Asia/Tehran")

    @Test
    fun `rolling window planner expands Shamsi monthly and yearly repeats into individual Gregorian events`() {
        val monthlyDay31 = Reminder(
            id = 100L,
            title = "Monthly Shamsi Bill",
            shamsiYear = 1405,
            shamsiMonth = 6,
            shamsiDay = 31, // 31 Shahrivar 1405
            hour = 10,
            minute = 0,
            repeat = ReminderRepeat.SHAMSI_MONTHLY
        )

        val plannedMonthly = RollingWindowPlanner.planProviderEvents(
            reminder = monthlyDay31,
            referenceToday = ShamsiDate(1405, 6, 15),
            zoneId = tehranZone
        )
        // Should expand ~25 individual non-RRULE events across the 24-month rolling window
        assertTrue(plannedMonthly.size >= 25)
        assertTrue(plannedMonthly.all { it.rrule == null && it.endEpochMillis != null })

        // Check clamping inside the generated window:
        // Index 0 = 1405-06-31, Index 1 = 1405-07-30, Index 6 = 1405-12-29, Index 7 = 1406-01-31
        assertEquals(ShamsiDate(1405, 6, 31), plannedMonthly[0].occurrenceDate)
        assertEquals(ShamsiDate(1405, 7, 30), plannedMonthly[1].occurrenceDate)
        assertEquals(ShamsiDate(1405, 12, 29), plannedMonthly[6].occurrenceDate)
        assertEquals(ShamsiDate(1406, 1, 31), plannedMonthly[7].occurrenceDate)

        // Yearly Shamsi repeat on Esfand 30 of leap year 1403
        val yearlyLeap = Reminder(
            id = 101L,
            title = "Leap Anniversary",
            shamsiYear = 1403,
            shamsiMonth = 12,
            shamsiDay = 30,
            hour = 12,
            minute = 0,
            repeat = ReminderRepeat.SHAMSI_YEARLY
        )
        val plannedYearly = RollingWindowPlanner.planProviderEvents(
            reminder = yearlyLeap,
            referenceToday = ShamsiDate(1405, 1, 1),
            zoneId = tehranZone
        )
        assertTrue(plannedYearly.size >= 5)
        // 1405, 1406, 1407 clamp to 12-29; 1408 (leap year) uses 12-30
        assertEquals(ShamsiDate(1405, 12, 29), plannedYearly[0].occurrenceDate)
        assertEquals(ShamsiDate(1406, 12, 29), plannedYearly[1].occurrenceDate)
        assertEquals(ShamsiDate(1407, 12, 29), plannedYearly[2].occurrenceDate)
        assertEquals(ShamsiDate(1408, 12, 30), plannedYearly[3].occurrenceDate)
    }

    @Test
    fun `weekly and daily repeats map to single Gregorian RRULE event with PT30M duration`() {
        val weekly = Reminder(
            id = 102L,
            title = "Weekly Standup",
            shamsiYear = 1405,
            shamsiMonth = 9,
            shamsiDay = 19,
            hour = 9,
            minute = 30,
            repeat = ReminderRepeat.WEEKLY
        )
        val planned = RollingWindowPlanner.planProviderEvents(
            reminder = weekly,
            referenceToday = ShamsiDate(1405, 9, 19),
            zoneId = tehranZone
        )
        assertEquals(1, planned.size)
        assertEquals("FREQ=WEEKLY", planned[0].rrule)
        assertEquals("PT30M", planned[0].duration)
        assertNull(planned[0].endEpochMillis)
        assertEquals(ReminderRepeat.WEEKLY, RollingWindowPlanner.parseProviderRrule("FREQ=WEEKLY"))
        assertEquals(ReminderRepeat.DAILY, RollingWindowPlanner.parseProviderRrule("FREQ=DAILY"))
    }

    @Test
    fun `Room schema v2 preserves reminders table from v1 and matches MIGRATION_1_2`() {
        assertEquals(1, NuraDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, NuraDatabase.MIGRATION_1_2.endVersion)

        val loader = javaClass.classLoader
        val schema1Stream = loader?.getResourceAsStream("com.nura.calendar.data.db.NuraDatabase/1.json")
        val schema2Stream = loader?.getResourceAsStream("com.nura.calendar.data.db.NuraDatabase/2.json")
        assertNotNull("Schema 1.json must be exported", schema1Stream)
        assertNotNull("Schema 2.json must be exported", schema2Stream)

        val json = Json { ignoreUnknownKeys = true }
        val s1 = json.parseToJsonElement(schema1Stream!!.bufferedReader().readText()).jsonObject
        val s2 = json.parseToJsonElement(schema2Stream!!.bufferedReader().readText()).jsonObject

        val entities1 = s1["database"]!!.jsonObject["entities"]!!.jsonArray
        val entities2 = s2["database"]!!.jsonObject["entities"]!!.jsonArray

        val remindersV1 = entities1.first {
            it.jsonObject["tableName"]?.jsonPrimitive?.content == "reminders"
        }
        val remindersV2 = entities2.first {
            it.jsonObject["tableName"]?.jsonPrimitive?.content == "reminders"
        }
        // Reminders table schema is 100% preserved across v1 -> v2 upgrade (zero data loss)
        assertEquals(remindersV1, remindersV2)

        val v2TableNames = entities2.map { it.jsonObject["tableName"]!!.jsonPrimitive.content }.toSet()
        assertEquals(
            setOf("reminders", "calendar_sync_links", "calendar_sync_tombstones"),
            v2TableNames
        )
    }
}
