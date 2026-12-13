package com.nura.calendar.data.backup

import com.nura.calendar.core.calendar.AgeCalculator
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndAgeCalculatorTest {

    @Test
    fun `age calculator computes exact Shamsi age and next birthday countdown`() {
        val today = ShamsiDate(1405, 9, 19)
        val birth = ShamsiDate(1375, 9, 19)
        val sameDay = AgeCalculator.calculate(birth, today)
        assertNotNull(sameDay)
        assertEquals(30, sameDay!!.years)
        assertEquals(0, sameDay.months)
        assertEquals(0, sameDay.days)
        assertTrue(sameDay.isBirthdayToday)
        assertEquals(0L, sameDay.daysUntilNextBirthday)

        // Birthday already passed this year -> next birthday in 1406
        val passedBirth = ShamsiDate(1375, 1, 1)
        val passedRes = AgeCalculator.calculate(passedBirth, today)
        assertNotNull(passedRes)
        assertFalse(passedRes!!.isBirthdayToday)
        assertEquals(ShamsiDate(1406, 1, 1), passedRes.nextBirthdayShamsi)
        assertTrue(passedRes.daysUntilNextBirthday > 0L)

        // Esfand 30 leap birthday clamps to Esfand 29 in non-leap year 1405
        val leapBirth = ShamsiDate(1375, 12, 30)
        val leapRes = AgeCalculator.calculate(leapBirth, today)
        assertNotNull(leapRes)
        assertEquals(ShamsiDate(1405, 12, 29), leapRes!!.nextBirthdayShamsi)

        // Future birth date returns null
        assertNull(AgeCalculator.calculate(ShamsiDate(1406, 1, 1), today))
    }

    @Test
    fun `backup JSON export and parse round-trip preserves all reminder fields and settings`() {
        val sample = Reminder(
            id = 7L,
            title = "جلسه تیم",
            category = "کاری",
            shamsiYear = 1405,
            shamsiMonth = 9,
            shamsiDay = 19,
            hour = 14,
            minute = 30,
            alertOffset = AlertOffset.MINUTES_15,
            repeat = ReminderRepeat.SHAMSI_MONTHLY,
            description = "مرور اسپرینت",
            location = "تهران",
            link = "https://example.com/meet",
            color = ReminderColor.GREEN,
            isCompleted = false
        )
        val settings = UserSettings(
            language = AppLanguage.PERSIAN,
            themeMode = AppThemeMode.DARK,
            persistentNotificationEnabled = true
        )

        val jsonText = BackupSerializer.exportToJson(listOf(sample), settings, 1796889600000L)
        val parsed = BackupSerializer.parseFromJson(jsonText).getOrThrow()

        assertEquals(1, parsed.schemaVersion)
        assertEquals("fa", parsed.settings.languageCode)
        assertEquals("dark", parsed.settings.themeModeId)
        assertTrue(parsed.settings.persistentNotificationEnabled)
        assertEquals(1, parsed.reminders.size)

        val restored = parsed.reminders.first().toDomain(1796889600000L)
        assertEquals(sample.title, restored.title)
        assertEquals(sample.category, restored.category)
        assertEquals(sample.anchorShamsiDate, restored.anchorShamsiDate)
        assertEquals(sample.alertOffset, restored.alertOffset)
        assertEquals(sample.repeat, restored.repeat)
        assertEquals(sample.location, restored.location)
        assertEquals(sample.link, restored.link)
        assertEquals(sample.color, restored.color)
        assertEquals(
            BackupSerializer.reminderDedupKey(sample),
            BackupSerializer.reminderDedupKey(restored)
        )

        // Malformed JSON fails gracefully
        assertTrue(BackupSerializer.parseFromJson("{not-valid-json").isFailure)
    }
}
