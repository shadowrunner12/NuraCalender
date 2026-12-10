package com.nura.calendar.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.nura.calendar.data.settings.AppLanguage

data class AppStrings(
    val appName: String,
    val goToToday: String,
    val previousMonth: String,
    val nextMonth: String,
    val remindersSectionTitle: String,
    val remindersEmptyState: String,
    val addReminderHint: String,
    val occasionsSectionTitle: String,
    val occasionsEmptyState: String,
    val officialCalendarBadge: String,
    val officialHolidayBadge: String,
    val unverifiedYearOccasionsNote: String,
    val languageToggleLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val themeMenuContentDescription: String
)

val PersianStrings = AppStrings(
    appName = "نورا",
    goToToday = "امروز",
    previousMonth = "ماه قبل",
    nextMonth = "ماه بعد",
    remindersSectionTitle = "یادآوری‌ها",
    remindersEmptyState = "یادآوری‌ای برای این روز ثبت نشده است.",
    addReminderHint = "برای افزودن یادآوری، روز مورد نظر را نگه دارید",
    occasionsSectionTitle = "مناسبت‌ها",
    occasionsEmptyState = "مناسبتی برای این روز ثبت نشده است.",
    officialCalendarBadge = "سالنمای رسمی کشور",
    officialHolidayBadge = "تعطیل رسمی",
    unverifiedYearOccasionsNote = "مناسبت‌های رسمی تنها برای سال‌های تأییدشده (۱۴۰۵ و ۱۴۰۶) بسته‌بندی شده‌اند.",
    languageToggleLabel = "EN",
    themeSystem = "هماهنگ با سیستم",
    themeLight = "حالت روشن",
    themeDark = "حالت تیره",
    themeMenuContentDescription = "تغییر پوسته"
)

val EnglishStrings = AppStrings(
    appName = "Nura",
    goToToday = "Today",
    previousMonth = "Previous month",
    nextMonth = "Next month",
    remindersSectionTitle = "Reminders",
    remindersEmptyState = "No reminders scheduled for this day.",
    addReminderHint = "Long-press any day to add a reminder",
    occasionsSectionTitle = "Occasions",
    occasionsEmptyState = "No official occasions for this day.",
    officialCalendarBadge = "Official Iranian Calendar",
    officialHolidayBadge = "Official Holiday",
    unverifiedYearOccasionsNote = "Official occasions are bundled only for verified Shamsi years (1405 & 1406).",
    languageToggleLabel = "فا",
    themeSystem = "System theme",
    themeLight = "Light theme",
    themeDark = "Dark theme",
    themeMenuContentDescription = "Theme mode"
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.PERSIAN -> PersianStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { PersianStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }
