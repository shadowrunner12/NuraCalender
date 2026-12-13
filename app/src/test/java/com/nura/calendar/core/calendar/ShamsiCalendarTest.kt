package com.nura.calendar.core.calendar

import com.nura.calendar.data.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ShamsiCalendarTest {

    @Test
    fun `required reference dates convert accurately in both directions`() {
        // 1405-09-19 = 2026-12-10 (Thursday)
        val azar19 = ShamsiDate(1405, 9, 19)
        assertEquals(LocalDate.of(2026, 12, 10), azar19.toLocalDate())
        assertEquals(azar19, ShamsiCalendar.gregorianToShamsi(2026, 12, 10))
        assertEquals(ShamsiWeekday.THURSDAY, azar19.weekday)

        // 1405-01-01 = 2026-03-21 (Saturday)
        val nowruz1405 = ShamsiDate(1405, 1, 1)
        assertEquals(LocalDate.of(2026, 3, 21), nowruz1405.toLocalDate())
        assertEquals(nowruz1405, ShamsiCalendar.gregorianToShamsi(2026, 3, 21))
        assertEquals(ShamsiWeekday.SATURDAY, nowruz1405.weekday)

        // 1403-12-30 = 2025-03-20 (5-year astronomical leap year 1403)
        assertTrue(ShamsiCalendar.isLeapYear(1403))
        assertFalse(ShamsiCalendar.isLeapYear(1404))
        val esfand30Leap = ShamsiDate(1403, 12, 30)
        assertEquals(LocalDate.of(2025, 3, 20), esfand30Leap.toLocalDate())
        assertEquals(esfand30Leap, ShamsiCalendar.gregorianToShamsi(2025, 3, 20))
    }

    @Test
    fun `official Iranian leap years between 1390 and 1420 match UT Calendar Center`() {
        val expectedLeapYears = setOf(1391, 1395, 1399, 1403, 1408, 1412, 1416, 1420)
        val actualLeapYears = (1390..1420).filter { ShamsiCalendar.isLeapYear(it) }.toSet()
        assertEquals(expectedLeapYears, actualLeapYears)
    }

    @Test
    fun `round trip conversion holds across 200 years day by day`() {
        val start = LocalDate.of(1925, 1, 1).toEpochDay()
        val end = LocalDate.of(2125, 12, 31).toEpochDay()
        var previousShamsi: ShamsiDate? = null

        for (epochDay in start..end) {
            val gregorian = LocalDate.ofEpochDay(epochDay)
            val shamsi = ShamsiCalendar.gregorianToShamsi(gregorian)
            val backToGregorian = ShamsiCalendar.shamsiToGregorian(shamsi)
            assertEquals("Round-trip mismatch on $gregorian", gregorian, backToGregorian)
            if (previousShamsi != null) {
                assertTrue(
                    "Shamsi ordering violated between $previousShamsi and $shamsi",
                    shamsi > previousShamsi
                )
            }
            previousShamsi = shamsi
        }
    }

    @Test
    fun `addMonthsClamped and addYearsClamped clamp day 30 and 31 to month last day`() {
        val shahrivar31 = ShamsiDate(1405, 6, 31)
        // Mehr has 30 days
        assertEquals(ShamsiDate(1405, 7, 30), ShamsiCalendar.addMonthsClamped(shahrivar31, 1))
        // Esfand 1405 (non-leap) has 29 days
        assertEquals(ShamsiDate(1405, 12, 29), ShamsiCalendar.addMonthsClamped(shahrivar31, 6))
        // Farvardin 1406 has 31 days again
        assertEquals(ShamsiDate(1406, 1, 31), ShamsiCalendar.addMonthsClamped(shahrivar31, 7))

        // Yearly clamp from Esfand 30 of leap year 1403 -> Esfand 29 of 1404 -> Esfand 30 of leap year 1408
        val leapDay = ShamsiDate(1403, 12, 30)
        assertEquals(ShamsiDate(1404, 12, 29), ShamsiCalendar.addYearsClamped(leapDay, 1))
        assertEquals(ShamsiDate(1408, 12, 30), ShamsiCalendar.addYearsClamped(leapDay, 5))
    }

    @Test
    fun `differenceBetween computes exact Shamsi years months days and total days`() {
        val d1 = ShamsiDate(1405, 1, 1)
        val d2 = ShamsiDate(1405, 9, 19)
        val diff = ShamsiCalendar.differenceBetween(d1, d2)
        assertEquals(0, diff.years)
        assertEquals(8, diff.months)
        assertEquals(18, diff.days)
        assertEquals(6 * 31L + 2 * 30L + 18L, diff.totalDays)
    }

    @Test
    fun `persian and english digit formatting converts cleanly`() {
        assertEquals("۱۴۰۵/۰۹/۱۹", PersianFormatters.formatDigits("1405/09/19", AppLanguage.PERSIAN))
        assertEquals("1405/09/19", PersianFormatters.formatDigits("۱۴۰۵/۰۹/۱۹", AppLanguage.ENGLISH))

        val shamsi = ShamsiDate(1405, 9, 22)
        val greg = shamsi.toLocalDate()
        assertEquals("۲۲/۰۹/۱۴۰۵", PersianFormatters.formatShamsiNumeric(shamsi, AppLanguage.PERSIAN))
        assertEquals("22/09/1405", PersianFormatters.formatShamsiNumeric(shamsi, AppLanguage.ENGLISH))
        assertEquals("۱۳/۱۲/۲۰۲۶", PersianFormatters.formatGregorianNumeric(greg, AppLanguage.PERSIAN))
        assertEquals("13/12/2026", PersianFormatters.formatGregorianNumeric(greg, AppLanguage.ENGLISH))
    }
}
