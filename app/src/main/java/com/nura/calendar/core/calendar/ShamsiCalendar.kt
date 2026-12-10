package com.nura.calendar.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

enum class ShamsiWeekday(val saturdayBasedIndex: Int) {
    SATURDAY(0),
    SUNDAY(1),
    MONDAY(2),
    TUESDAY(3),
    WEDNESDAY(4),
    THURSDAY(5),
    FRIDAY(6);

    val isFriday: Boolean
        get() = this == FRIDAY

    companion object {
        fun fromJavaDayOfWeek(dayOfWeek: DayOfWeek): ShamsiWeekday = when (dayOfWeek) {
            DayOfWeek.SATURDAY -> SATURDAY
            DayOfWeek.SUNDAY -> SUNDAY
            DayOfWeek.MONDAY -> MONDAY
            DayOfWeek.TUESDAY -> TUESDAY
            DayOfWeek.WEDNESDAY -> WEDNESDAY
            DayOfWeek.THURSDAY -> THURSDAY
            DayOfWeek.FRIDAY -> FRIDAY
        }
    }
}

data class ShamsiDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<ShamsiDate> {

    init {
        require(month in 1..12) { "Invalid Shamsi month: $month" }
        val maxDays = ShamsiCalendar.daysInMonth(year, month)
        require(day in 1..maxDays) {
            "Invalid Shamsi day: $day for year=$year month=$month (max=$maxDays)"
        }
    }

    override fun compareTo(other: ShamsiDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toLocalDate(): LocalDate = ShamsiCalendar.shamsiToGregorian(this)

    fun toEpochDay(): Long = toLocalDate().toEpochDay()

    val weekday: ShamsiWeekday
        get() = ShamsiWeekday.fromJavaDayOfWeek(toLocalDate().dayOfWeek)

    val yearMonth: ShamsiYearMonth
        get() = ShamsiYearMonth(year, month)

    fun plusDays(days: Long): ShamsiDate =
        ShamsiCalendar.gregorianToShamsi(toLocalDate().plusDays(days))

    fun formatIso(): String = "%04d-%02d-%02d".format(java.util.Locale.US, year, month, day)

    companion object {
        fun today(zoneId: ZoneId = ZoneId.systemDefault()): ShamsiDate =
            ShamsiCalendar.gregorianToShamsi(LocalDate.now(zoneId))

        fun fromLocalDate(date: LocalDate): ShamsiDate =
            ShamsiCalendar.gregorianToShamsi(date)

        fun fromEpochDay(epochDay: Long): ShamsiDate =
            ShamsiCalendar.gregorianToShamsi(LocalDate.ofEpochDay(epochDay))
    }
}

data class ShamsiYearMonth(
    val year: Int,
    val month: Int
) : Comparable<ShamsiYearMonth> {

    init {
        require(month in 1..12) { "Invalid Shamsi month: $month" }
    }

    val totalMonths: Int
        get() = year * 12 + (month - 1)

    val daysInMonth: Int
        get() = ShamsiCalendar.daysInMonth(year, month)

    fun firstDay(): ShamsiDate = ShamsiDate(year, month, 1)

    fun atDayClamped(day: Int): ShamsiDate =
        ShamsiDate(year, month, day.coerceIn(1, daysInMonth))

    fun plusMonths(deltaMonths: Int): ShamsiYearMonth {
        val target = totalMonths + deltaMonths
        val newYear = Math.floorDiv(target, 12)
        val newMonth = Math.floorMod(target, 12) + 1
        return ShamsiYearMonth(newYear, newMonth)
    }

    fun monthsUntil(other: ShamsiYearMonth): Int = other.totalMonths - this.totalMonths

    override fun compareTo(other: ShamsiYearMonth): Int =
        totalMonths.compareTo(other.totalMonths)
}

data class DateDifference(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long
)

object ShamsiCalendar {

    /**
     * Astronomical Jalali break years (-61..3178) verified against the official
     * Iranian Calendar Center (Institute of Geophysics, University of Tehran)
     * leap-year table, accurately marking 5-year leap cycles such as 1403 and 1408.
     */
    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private data class JalCalResult(
        val isLeap: Boolean,
        val gregorianYear: Int,
        val marchDayOfFarvardin1: Int
    )

    private fun jalCal(shamsiYear: Int): JalCalResult {
        val bl = BREAKS.size
        require(shamsiYear >= BREAKS[0] && shamsiYear < BREAKS[bl - 1]) {
            "Unsupported Shamsi year: $shamsiYear"
        }
        val gy = shamsiYear + 621
        var leapJ = -14
        var jp = BREAKS[0]
        var jump = 0

        for (i in 1 until bl) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (shamsiYear < jm) {
                break
            }
            leapJ += Math.floorDiv(jump, 33) * 8 + Math.floorDiv(Math.floorMod(jump, 33), 4)
            jp = jm
        }

        var n = shamsiYear - jp
        leapJ += Math.floorDiv(n, 33) * 8 + Math.floorDiv(Math.floorMod(n, 33) + 3, 4)
        if (Math.floorMod(jump, 33) == 4 && (jump - n) == 4) {
            leapJ += 1
        }

        val leapG = Math.floorDiv(gy, 4) - Math.floorDiv((Math.floorDiv(gy, 100) + 1) * 3, 4) - 150
        val march = 20 + leapJ - leapG

        if ((jump - n) < 6) {
            n = n - jump + Math.floorDiv(jump + 4, 33) * 33
        }
        var leap = Math.floorMod(Math.floorMod(n + 1, 33) - 1, 4)
        if (leap == -1) {
            leap = 4
        }
        return JalCalResult(
            isLeap = (leap == 0),
            gregorianYear = gy,
            marchDayOfFarvardin1 = march
        )
    }

    fun isLeapYear(shamsiYear: Int): Boolean = jalCal(shamsiYear).isLeap

    fun daysInMonth(shamsiYear: Int, shamsiMonth: Int): Int {
        require(shamsiMonth in 1..12) { "Invalid Shamsi month: $shamsiMonth" }
        return when {
            shamsiMonth <= 6 -> 31
            shamsiMonth <= 11 -> 30
            isLeapYear(shamsiYear) -> 30
            else -> 29
        }
    }

    fun shamsiToGregorian(shamsiDate: ShamsiDate): LocalDate =
        shamsiToGregorian(shamsiDate.year, shamsiDate.month, shamsiDate.day)

    fun shamsiToGregorian(year: Int, month: Int, day: Int): LocalDate {
        require(month in 1..12) { "Invalid Shamsi month: $month" }
        val maxDay = daysInMonth(year, month)
        require(day in 1..maxDay) { "Invalid Shamsi day: $day for $year-$month" }

        val cal = jalCal(year)
        val farvardin1 = LocalDate.of(cal.gregorianYear, 3, 1)
            .plusDays((cal.marchDayOfFarvardin1 - 1).toLong())
        val dayOffset = if (month <= 7) {
            (month - 1) * 31L + (day - 1)
        } else {
            6 * 31L + (month - 7) * 30L + (day - 1)
        }
        return farvardin1.plusDays(dayOffset)
    }

    fun gregorianToShamsi(date: LocalDate): ShamsiDate =
        gregorianToShamsi(date.year, date.monthValue, date.dayOfMonth)

    fun gregorianToShamsi(gy: Int, gm: Int, gd: Int): ShamsiDate {
        val target = LocalDate.of(gy, gm, gd)
        var jy = gy - 621
        val cal = jalCal(jy)
        val farvardin1 = LocalDate.of(gy, 3, 1)
            .plusDays((cal.marchDayOfFarvardin1 - 1).toLong())

        var k = (target.toEpochDay() - farvardin1.toEpochDay()).toInt()
        if (k >= 0) {
            if (k <= 185) {
                val jm = 1 + (k / 31)
                val jd = (k % 31) + 1
                return ShamsiDate(jy, jm, jd)
            }
            k -= 186
        } else {
            jy -= 1
            val prevCal = jalCal(jy)
            val prevFarvardin1 = LocalDate.of(prevCal.gregorianYear, 3, 1)
                .plusDays((prevCal.marchDayOfFarvardin1 - 1).toLong())
            k = (target.toEpochDay() - prevFarvardin1.toEpochDay()).toInt()
            if (k <= 185) {
                val jm = 1 + (k / 31)
                val jd = (k % 31) + 1
                return ShamsiDate(jy, jm, jd)
            }
            k -= 186
        }
        val jm = 7 + (k / 30)
        val jd = (k % 30) + 1
        return ShamsiDate(jy, jm, jd)
    }

    /**
     * Adds [monthsToAdd] Shamsi months to [anchor], clamping days 30/31 to the target month's last day.
     */
    fun addMonthsClamped(anchor: ShamsiDate, monthsToAdd: Int): ShamsiDate =
        anchor.yearMonth.plusMonths(monthsToAdd).atDayClamped(anchor.day)

    /**
     * Adds [yearsToAdd] Shamsi years to [anchor], clamping day 30 of Esfand in a leap year
     * to day 29 in a non-leap year.
     */
    fun addYearsClamped(anchor: ShamsiDate, yearsToAdd: Int): ShamsiDate {
        val targetYear = anchor.year + yearsToAdd
        val maxDays = daysInMonth(targetYear, anchor.month)
        return ShamsiDate(targetYear, anchor.month, anchor.day.coerceAtMost(maxDays))
    }

    fun differenceBetween(first: ShamsiDate, second: ShamsiDate): DateDifference {
        val totalDays = abs(second.toEpochDay() - first.toEpochDay())
        val start = minOf(first, second)
        val end = maxOf(first, second)

        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day

        if (days < 0) {
            val prevMonth = end.yearMonth.plusMonths(-1)
            days += prevMonth.daysInMonth
            months -= 1
        }
        if (months < 0) {
            months += 12
            years -= 1
        }
        return DateDifference(
            years = years,
            months = months,
            days = days,
            totalDays = totalDays
        )
    }
}
