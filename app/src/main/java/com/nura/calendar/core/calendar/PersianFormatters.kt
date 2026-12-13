package com.nura.calendar.core.calendar

import com.nura.calendar.data.settings.AppLanguage
import java.time.LocalDate
import java.time.Month

object PersianFormatters {

    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val SHAMSI_MONTHS_FA = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val SHAMSI_MONTHS_EN = arrayOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
        "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
    )

    private val GREGORIAN_MONTHS_FA = arrayOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    private val GREGORIAN_MONTHS_EN = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val WEEKDAYS_FULL_FA = mapOf(
        ShamsiWeekday.SATURDAY to "شنبه",
        ShamsiWeekday.SUNDAY to "یک‌شنبه",
        ShamsiWeekday.MONDAY to "دوشنبه",
        ShamsiWeekday.TUESDAY to "سه‌شنبه",
        ShamsiWeekday.WEDNESDAY to "چهارشنبه",
        ShamsiWeekday.THURSDAY to "پنج‌شنبه",
        ShamsiWeekday.FRIDAY to "جمعه"
    )

    private val WEEKDAYS_GRID_FA = mapOf(
        ShamsiWeekday.SATURDAY to "شنبه",
        ShamsiWeekday.SUNDAY to "یک‌شنبه",
        ShamsiWeekday.MONDAY to "دوشنبه",
        ShamsiWeekday.TUESDAY to "سه‌شنبه",
        ShamsiWeekday.WEDNESDAY to "چهارشنبه",
        ShamsiWeekday.THURSDAY to "پنج‌شنبه",
        ShamsiWeekday.FRIDAY to "جمعه"
    )

    private val WEEKDAYS_FULL_EN = mapOf(
        ShamsiWeekday.SATURDAY to "Saturday",
        ShamsiWeekday.SUNDAY to "Sunday",
        ShamsiWeekday.MONDAY to "Monday",
        ShamsiWeekday.TUESDAY to "Tuesday",
        ShamsiWeekday.WEDNESDAY to "Wednesday",
        ShamsiWeekday.THURSDAY to "Thursday",
        ShamsiWeekday.FRIDAY to "Friday"
    )

    private val WEEKDAYS_GRID_EN = mapOf(
        ShamsiWeekday.SATURDAY to "Sat",
        ShamsiWeekday.SUNDAY to "Sun",
        ShamsiWeekday.MONDAY to "Mon",
        ShamsiWeekday.TUESDAY to "Tue",
        ShamsiWeekday.WEDNESDAY to "Wed",
        ShamsiWeekday.THURSDAY to "Thu",
        ShamsiWeekday.FRIDAY to "Fri"
    )

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(PERSIAN_DIGITS[ch - '0'])
                in '٠'..'٩' -> sb.append(PERSIAN_DIGITS[ch - '٠'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val faIndex = PERSIAN_DIGITS.indexOf(ch)
            val arIndex = ARABIC_DIGITS.indexOf(ch)
            when {
                faIndex >= 0 -> sb.append(('0'.code + faIndex).toChar())
                arIndex >= 0 -> sb.append(('0'.code + arIndex).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDigits(value: String, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> toPersianDigits(value)
        AppLanguage.ENGLISH -> toAsciiDigits(value)
    }

    fun formatNumber(value: Int, language: AppLanguage): String =
        formatDigits(value.toString(), language)

    fun formatNumber(value: Long, language: AppLanguage): String =
        formatDigits(value.toString(), language)

    fun shamsiMonthName(month: Int, language: AppLanguage): String {
        require(month in 1..12)
        return when (language) {
            AppLanguage.PERSIAN -> SHAMSI_MONTHS_FA[month - 1]
            AppLanguage.ENGLISH -> SHAMSI_MONTHS_EN[month - 1]
        }
    }

    fun gregorianMonthName(month: Month, language: AppLanguage): String =
        gregorianMonthName(month.value, language)

    fun gregorianMonthName(month: Int, language: AppLanguage): String {
        require(month in 1..12)
        return when (language) {
            AppLanguage.PERSIAN -> GREGORIAN_MONTHS_FA[month - 1]
            AppLanguage.ENGLISH -> GREGORIAN_MONTHS_EN[month - 1]
        }
    }

    fun weekdayName(weekday: ShamsiWeekday, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> WEEKDAYS_FULL_FA.getValue(weekday)
        AppLanguage.ENGLISH -> WEEKDAYS_FULL_EN.getValue(weekday)
    }

    fun weekdayGridHeader(weekday: ShamsiWeekday, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> WEEKDAYS_GRID_FA.getValue(weekday)
        AppLanguage.ENGLISH -> WEEKDAYS_GRID_EN.getValue(weekday)
    }

    fun formatShamsiDayMonth(date: ShamsiDate, language: AppLanguage): String =
        "${formatNumber(date.day, language)} ${shamsiMonthName(date.month, language)}"

    fun formatShamsiFull(date: ShamsiDate, language: AppLanguage): String =
        "${weekdayName(date.weekday, language)} ${formatNumber(date.day, language)} ${shamsiMonthName(date.month, language)} ${formatNumber(date.year, language)}"

    fun formatGregorianFull(date: LocalDate, language: AppLanguage): String =
        "${formatNumber(date.dayOfMonth, language)} ${gregorianMonthName(date.monthValue, language)} ${formatNumber(date.year, language)}"

    fun formatShamsiNumeric(date: ShamsiDate, language: AppLanguage): String =
        formatDigits(
            String.format(java.util.Locale.US, "%02d/%02d/%04d", date.day, date.month, date.year),
            language
        )

    fun formatGregorianNumeric(date: LocalDate, language: AppLanguage): String =
        formatDigits(
            String.format(java.util.Locale.US, "%02d/%02d/%04d", date.dayOfMonth, date.monthValue, date.year),
            language
        )

    fun formatGregorianMonthSpanForGrid(
        firstDayGregorian: LocalDate,
        lastDayGregorian: LocalDate,
        language: AppLanguage
    ): String {
        val m1 = gregorianMonthName(firstDayGregorian.monthValue, language)
        val m2 = gregorianMonthName(lastDayGregorian.monthValue, language)
        val y1 = formatNumber(firstDayGregorian.year, language)
        val y2 = formatNumber(lastDayGregorian.year, language)
        return when {
            firstDayGregorian.year == lastDayGregorian.year && firstDayGregorian.monthValue == lastDayGregorian.monthValue ->
                "$m1 $y1"
            firstDayGregorian.year == lastDayGregorian.year ->
                "$m1 – $m2 $y1"
            else ->
                "$m1 $y1 – $m2 $y2"
        }
    }
}
