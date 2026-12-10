package com.nura.calendar.data.occasions

import com.nura.calendar.core.calendar.ShamsiCalendar
import com.nura.calendar.core.calendar.ShamsiDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OccasionRepositoryTest {

    private val repository = OccasionRepository { path ->
        javaClass.classLoader?.getResourceAsStream(path)
    }

    @Test
    fun `1405 and 1406 bundled JSON files parse and pass calendar bounds`() {
        for (year in listOf(1405, 1406)) {
            val file = repository.getYearFile(year)
            assertNotNull("Expected bundled file for $year", file)
            assertEquals(year, file!!.shamsiYear)
            assertTrue(file.source.officialUrl.contains("calendar.ut.ac.ir"))
            assertTrue(file.occasions.isNotEmpty())

            for (entry in file.occasions) {
                assertTrue("Invalid month in $year: $entry", entry.month in 1..12)
                val maxDay = ShamsiCalendar.daysInMonth(year, entry.month)
                assertTrue("Invalid day in $year: $entry", entry.day in 1..maxDay)
                assertTrue("Blank Persian title in $year: $entry", entry.titleFa.isNotBlank())
                assertTrue("Blank English title in $year: $entry", entry.titleEn.isNotBlank())
            }
        }
    }

    @Test
    fun `official holiday counts and lunar shifts match University of Tehran calendars`() {
        val holidays1405 = (1..12).flatMap { m ->
            repository.getHolidayDaysInMonth(1405, m).map { d -> m to d }
        }
        val holidays1406 = (1..12).flatMap { m ->
            repository.getHolidayDaysInMonth(1406, m).map { d -> m to d }
        }

        assertEquals(26, holidays1405.size)
        assertEquals(27, holidays1406.size)

        // Verify 1405-09-19 occasion (Supreme Council of the Cultural Revolution)
        val azar19Occasions = repository.getOccasionsForDate(ShamsiDate(1405, 9, 19))
        assertTrue(azar19Occasions.any { it.titleFa.contains("شورای عالی انقلاب فرهنگی") })
        assertFalse(repository.isOfficialHoliday(ShamsiDate(1405, 9, 19)))

        // Verify lunar shifts between 1405 and 1406 (never static!)
        assertTrue(repository.isOfficialHoliday(ShamsiDate(1405, 5, 22))) // Imam Reza martyrdom 1405
        assertTrue(repository.isOfficialHoliday(ShamsiDate(1406, 5, 12))) // Imam Reza martyrdom 1406
        assertTrue(repository.isOfficialHoliday(ShamsiDate(1405, 8, 22))) // Fatimah Zahra martyrdom 1405
        assertTrue(repository.isOfficialHoliday(ShamsiDate(1406, 8, 11))) // Fatimah Zahra martyrdom 1406
    }

    @Test
    fun `unverified years are left out and never guessed`() {
        assertFalse(repository.isYearVerified(1404))
        assertFalse(repository.isYearVerified(1407))
        assertTrue(repository.getOccasionsForDate(ShamsiDate(1407, 1, 1)).isEmpty())
    }
}
