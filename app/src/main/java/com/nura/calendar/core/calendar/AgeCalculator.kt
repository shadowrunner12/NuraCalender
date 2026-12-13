package com.nura.calendar.core.calendar

data class AgeCalculationResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDaysLived: Long,
    val nextBirthdayShamsi: ShamsiDate,
    val daysUntilNextBirthday: Long,
    val isBirthdayToday: Boolean
)

object AgeCalculator {

    /**
     * Computes exact Shamsi age, total days lived, and days remaining until the next Shamsi birthday.
     * Clamps Esfand 30 birthdays to Esfand 29 in non-leap Shamsi years.
     */
    fun calculate(birthDate: ShamsiDate, today: ShamsiDate): AgeCalculationResult? {
        if (birthDate > today) return null

        val diff = ShamsiCalendar.differenceBetween(birthDate, today)
        val birthdayThisYear = ShamsiDate(
            year = today.year,
            month = birthDate.month,
            day = birthDate.day.coerceAtMost(ShamsiCalendar.daysInMonth(today.year, birthDate.month))
        )
        val isBirthdayToday = birthdayThisYear == today
        val nextBirthday = if (birthdayThisYear >= today) {
            birthdayThisYear
        } else {
            val nextYear = today.year + 1
            ShamsiDate(
                year = nextYear,
                month = birthDate.month,
                day = birthDate.day.coerceAtMost(ShamsiCalendar.daysInMonth(nextYear, birthDate.month))
            )
        }
        val daysUntil = nextBirthday.toEpochDay() - today.toEpochDay()

        return AgeCalculationResult(
            years = diff.years,
            months = diff.months,
            days = diff.days,
            totalDaysLived = diff.totalDays,
            nextBirthdayShamsi = nextBirthday,
            daysUntilNextBirthday = daysUntil,
            isBirthdayToday = isBirthdayToday
        )
    }
}
