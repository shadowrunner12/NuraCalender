package com.nura.calendar.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.AppLanguage

data class AppStrings(
    val appName: String,
    val goToToday: String,
    val previousMonth: String,
    val nextMonth: String,
    val remindersSectionTitle: String,
    val remindersEmptyState: String,
    val addReminderHint: String,
    val addReminderTitle: String,
    val editReminderTitle: String,
    val allRemindersTitle: String,
    val viewAllReminders: String,
    val searchRemindersPlaceholder: String,
    val noSearchResults: String,
    val fieldTitle: String,
    val fieldTitleRequiredError: String,
    val fieldCategory: String,
    val presetCategories: List<String>,
    val fieldDateAndTime: String,
    val moreDetailsSection: String,
    val fieldAlert: String,
    val fieldRepeat: String,
    val fieldDescription: String,
    val fieldLocation: String,
    val fieldLink: String,
    val fieldColor: String,
    val saveButton: String,
    val cancelButton: String,
    val deleteButton: String,
    val confirmButton: String,
    val deleteConfirmMessage: String,
    val timeAtLabel: String,
    val yearLabel: String,
    val monthLabel: String,
    val dayLabel: String,
    val hourLabel: String,
    val minuteLabel: String,
    val exactAlarmBannerTitle: String,
    val exactAlarmBannerBody: String,
    val exactAlarmGrantAction: String,
    val filterAll: String,
    val filterActive: String,
    val filterCompleted: String,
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
) {
    fun alertOffsetLabel(offset: AlertOffset, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> when (offset) {
            AlertOffset.AT_TIME -> "در همان لحظه"
            AlertOffset.MINUTES_5 -> "۵ دقیقه قبل"
            AlertOffset.MINUTES_15 -> "۱۵ دقیقه قبل"
            AlertOffset.MINUTES_30 -> "۳۰ دقیقه قبل"
            AlertOffset.HOURS_1 -> "۱ ساعت قبل"
            AlertOffset.DAYS_1 -> "۱ روز قبل"
            AlertOffset.NONE -> "بدون هشدار"
        }
        AppLanguage.ENGLISH -> when (offset) {
            AlertOffset.AT_TIME -> "At time of reminder"
            AlertOffset.MINUTES_5 -> "5 minutes before"
            AlertOffset.MINUTES_15 -> "15 minutes before"
            AlertOffset.MINUTES_30 -> "30 minutes before"
            AlertOffset.HOURS_1 -> "1 hour before"
            AlertOffset.DAYS_1 -> "1 day before"
            AlertOffset.NONE -> "No alert"
        }
    }

    fun repeatLabel(repeat: ReminderRepeat, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> when (repeat) {
            ReminderRepeat.NONE -> "بدون تکرار"
            ReminderRepeat.DAILY -> "روزانه"
            ReminderRepeat.WEEKLY -> "هفتگی"
            ReminderRepeat.SHAMSI_MONTHLY -> "ماهانه (شمسی)"
            ReminderRepeat.SHAMSI_YEARLY -> "سالانه (شمسی)"
        }
        AppLanguage.ENGLISH -> when (repeat) {
            ReminderRepeat.NONE -> "Does not repeat"
            ReminderRepeat.DAILY -> "Daily"
            ReminderRepeat.WEEKLY -> "Weekly"
            ReminderRepeat.SHAMSI_MONTHLY -> "Monthly (Shamsi)"
            ReminderRepeat.SHAMSI_YEARLY -> "Yearly (Shamsi)"
        }
    }

    fun colorLabel(color: ReminderColor, language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> when (color) {
            ReminderColor.RED -> "قرمز"
            ReminderColor.GREEN -> "سبز"
            ReminderColor.YELLOW -> "زرد"
            ReminderColor.BLUE -> "آبی"
        }
        AppLanguage.ENGLISH -> when (color) {
            ReminderColor.RED -> "Red"
            ReminderColor.GREEN -> "Green"
            ReminderColor.YELLOW -> "Yellow"
            ReminderColor.BLUE -> "Blue"
        }
    }
}

val PersianStrings = AppStrings(
    appName = "نورا",
    goToToday = "امروز",
    previousMonth = "ماه قبل",
    nextMonth = "ماه بعد",
    remindersSectionTitle = "یادآوری‌ها",
    remindersEmptyState = "یادآوری‌ای برای این روز ثبت نشده است.",
    addReminderHint = "برای افزودن یادآوری، روی هر روز نگه دارید یا + را بزنید",
    addReminderTitle = "افزودن یادآوری",
    editReminderTitle = "ویرایش یادآوری",
    allRemindersTitle = "همه یادآوری‌ها",
    viewAllReminders = "همه",
    searchRemindersPlaceholder = "جستجو در عنوان، دسته‌بندی، مکان یا توضیحات...",
    noSearchResults = "یادآوری‌ای یافت نشد.",
    fieldTitle = "عنوان",
    fieldTitleRequiredError = "وارد کردن عنوان الزامی است",
    fieldCategory = "دسته‌بندی",
    presetCategories = listOf("شخصی", "کاری", "جلسه", "تولد"),
    fieldDateAndTime = "تاریخ",
    moreDetailsSection = "اطلاعات بیشتر",
    fieldAlert = "هشدار",
    fieldRepeat = "تکرار",
    fieldDescription = "توضیحات",
    fieldLocation = "مکان",
    fieldLink = "لینک",
    fieldColor = "رنگ",
    saveButton = "ثبت",
    cancelButton = "انصراف",
    deleteButton = "حذف",
    confirmButton = "تأیید",
    deleteConfirmMessage = "آیا از حذف این یادآوری مطمئن هستید؟",
    timeAtLabel = "ساعت",
    yearLabel = "سال",
    monthLabel = "ماه",
    dayLabel = "روز",
    hourLabel = "ساعت",
    minuteLabel = "دقیقه",
    exactAlarmBannerTitle = "مجوز هشدار دقیق فعال نیست",
    exactAlarmBannerBody = "برای اجرای دقیق یادآوری در ثانیه مقرر، مجوز هشدار دقیق را در تنظیمات فعال کنید.",
    exactAlarmGrantAction = "فعال‌سازی مجوز",
    filterAll = "همه",
    filterActive = "فعال",
    filterCompleted = "انجام‌شده",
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
    addReminderHint = "Long-press any day or tap + to add a reminder",
    addReminderTitle = "Add Reminder",
    editReminderTitle = "Edit Reminder",
    allRemindersTitle = "All Reminders",
    viewAllReminders = "View all",
    searchRemindersPlaceholder = "Search title, category, location, or notes...",
    noSearchResults = "No matching reminders found.",
    fieldTitle = "Title",
    fieldTitleRequiredError = "Title is required",
    fieldCategory = "Category",
    presetCategories = listOf("Personal", "Work", "Meeting", "Birthday"),
    fieldDateAndTime = "Date & Time",
    moreDetailsSection = "More details",
    fieldAlert = "Alert",
    fieldRepeat = "Repeat",
    fieldDescription = "Description",
    fieldLocation = "Location",
    fieldLink = "Link",
    fieldColor = "Color",
    saveButton = "Save",
    cancelButton = "Cancel",
    deleteButton = "Delete",
    confirmButton = "Confirm",
    deleteConfirmMessage = "Delete this reminder permanently?",
    timeAtLabel = "at",
    yearLabel = "Year",
    monthLabel = "Month",
    dayLabel = "Day",
    hourLabel = "Hour",
    minuteLabel = "Minute",
    exactAlarmBannerTitle = "Exact alarm permission required",
    exactAlarmBannerBody = "Grant exact alarm access so reminders ring at the exact scheduled minute.",
    exactAlarmGrantAction = "Grant access",
    filterAll = "All",
    filterActive = "Active",
    filterCompleted = "Completed",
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
