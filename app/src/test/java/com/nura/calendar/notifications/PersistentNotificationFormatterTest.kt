package com.nura.calendar.notifications

import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class PersistentNotificationFormatterTest {

    @Test
    fun `persistent notification texts show Shamsi weekday and date with Gregorian subtitle and zero Hijri`() {
        val shamsi = ShamsiDate(1405, 9, 19)
        val fa = PersistentDateNotificationManager.formatTexts(
            shamsiDate = shamsi,
            language = AppLanguage.PERSIAN
        )
        assertEquals("۱۹", fa.dayNumberText)
        assertEquals("پنج‌شنبه ۱۹ آذر ۱۴۰۵", fa.titleText)
        assertEquals("۱۰ دسامبر ۲۰۲۶", fa.subtitleText)
        assertFalse(fa.subtitleText.contains("جمادی"))
        assertFalse(fa.subtitleText.contains("رمضان"))

        val en = PersistentDateNotificationManager.formatTexts(
            shamsiDate = shamsi,
            language = AppLanguage.ENGLISH
        )
        assertEquals("19", en.dayNumberText)
        assertEquals("Thursday 19 Azar 1405", en.titleText)
        assertEquals("10 December 2026", en.subtitleText)
    }

    @Test
    fun `computeNextMidnightTriggerMillis schedules just past next local midnight`() {
        val zone = ZoneId.of("Asia/Tehran")
        val today = LocalDate.of(2026, 12, 10)
        val expected = LocalDate.of(2026, 12, 11)
            .atStartOfDay(zone)
            .plusSeconds(2)
            .toInstant()
            .toEpochMilli()

        val actual = PersistentDateNotificationManager.computeNextMidnightTriggerMillis(today, zone)
        assertEquals(expected, actual)
        assertTrue(actual > today.atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli())
    }
}
