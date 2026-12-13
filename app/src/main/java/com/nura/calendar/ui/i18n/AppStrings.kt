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
    val themeMenuContentDescription: String,
    val settingsTitle: String,
    val settingsLanguageHeader: String,
    val settingsLanguagePersian: String,
    val settingsLanguageEnglish: String,
    val settingsThemeHeader: String,
    val settingsPersistentNotificationTitle: String,
    val settingsPersistentNotificationSubtitle: String,
    val notificationPermissionMissingNote: String,
    val grantNotificationPermissionButton: String,
    val settingsExactAlarmStatusGranted: String,
    val settingsBatteryHelpTitle: String,
    val settingsBatteryHelpSubtitle: String,
    val batteryHelpScreenTitle: String,
    val batteryStatusUnrestricted: String,
    val batteryStatusOptimized: String,
    val openBatterySettingsButton: String,
    val openAppInfoButton: String,
    val batterySamsungTitle: String,
    val batterySamsungSteps: List<String>,
    val batteryXiaomiTitle: String,
    val batteryXiaomiSteps: List<String>,
    val batteryGeneralTitle: String,
    val batteryGeneralSteps: List<String>,
    val syncSectionTitle: String,
    val syncSectionSubtitle: String,
    val syncPermissionDeniedNote: String,
    val grantCalendarPermissionButton: String,
    val selectDeviceCalendarLabel: String,
    val noWritableCalendarsFound: String,
    val syncNowButton: String,
    val syncingInProgressLabel: String,
    val syncSuccessTemplate: String,
    val dateToolsTitle: String,
    val jumpToDateTitle: String,
    val jumpToDateButton: String,
    val tabConverter: String,
    val tabDifference: String,
    val tabAge: String,
    val shamsiToGregorianTitle: String,
    val gregorianToShamsiTitle: String,
    val pickShamsiDateButton: String,
    val gregorianInputLabel: String,
    val invalidGregorianDateError: String,
    val convertedResultLabel: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val differenceResultSummary: String,
    val totalDaysLabel: String,
    val birthDateLabel: String,
    val ageResultHeader: String,
    val ageFutureError: String,
    val nextBirthdayLabel: String,
    val happyBirthdayTodayLabel: String,
    val daysRemainingSuffix: String,
    val daysLivedLabel: String,
    val gregorianBirthDateLabel: String,
    val yearsUnit: String,
    val monthsUnit: String,
    val daysUnit: String,
    val backupSectionTitle: String,
    val backupSectionSubtitle: String,
    val exportBackupButton: String,
    val restoreBackupButton: String,
    val backupExportSuccess: String,
    val backupRestoreSuccessTemplate: String,
    val backupFailedMessage: String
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
    themeMenuContentDescription = "تغییر پوسته",
    settingsTitle = "تنظیمات",
    settingsLanguageHeader = "زبان برنامه",
    settingsLanguagePersian = "فارسی (راست‌به‌چپ)",
    settingsLanguageEnglish = "English (LTR)",
    settingsThemeHeader = "پوسته نمایش",
    settingsPersistentNotificationTitle = "اعلان دائمی تاریخ در نوار وضعیت",
    settingsPersistentNotificationSubtitle = "نمایش بی‌صدای روز هفته، تاریخ شمسی و میلادی به همراه آیکون عدد روز؛ به‌روزرسانی خودکار در نیمه‌شب و بازنمایی پس از بستن اعلان در اندروید ۱۴+",
    notificationPermissionMissingNote = "مجوز نمایش اعلان (POST_NOTIFICATIONS) هنوز اعطا نشده است.",
    grantNotificationPermissionButton = "اعطای مجوز اعلان",
    settingsExactAlarmStatusGranted = "مجوز هشدار دقیق (Exact Alarm) فعال است",
    settingsBatteryHelpTitle = "راهنمای جلوگیری از توقف در پس‌زمینه (سامسونگ و شیائومی)",
    settingsBatteryHelpSubtitle = "تنظیمات پیشنهادی باتری برای پایداری اعلان دائمی تاریخ و هشدارهای دقیق",
    batteryHelpScreenTitle = "راهنمای بهینه‌سازی باتری",
    batteryStatusUnrestricted = "وضعیت فعلی: نورا از محدودیت باتری معاف است (بهینه)",
    batteryStatusOptimized = "وضعیت فعلی: بهینه‌سازی باتری برای نورا فعال است (ممکن است در پس‌زمینه محدود شود)",
    openBatterySettingsButton = "باز کردن تنظیمات بهینه‌سازی باتری",
    openAppInfoButton = "باز کردن صفحه اطلاعات برنامه (App Info)",
    batterySamsungTitle = "گوشی‌های سامسونگ (Samsung One UI)",
    batterySamsungSteps = listOf(
        "۱. وارد تنظیمات گوشی (Settings) ← برنامه‌ها (Apps) ← نورا (Nura) شوید.",
        "۲. بخش باتری (Battery) را باز کرده و گزینه «نامحدود» (Unrestricted) را انتخاب کنید.",
        "۳. در تنظیمات گوشی به مراقبت دستگاه (Device Care) ← باتری (Battery) ← محدودیت‌های استفاده در پس‌زمینه (Background usage limits) بروید.",
        "۴. وارد «برنامه‌هایی که هرگز به خواب نمی‌روند» (Never auto sleeping apps) شوید و نورا را اضافه کنید."
    ),
    batteryXiaomiTitle = "گوشی‌های شیائومی، ردمی و پوکو (Xiaomi MIUI / HyperOS)",
    batteryXiaomiSteps = listOf(
        "۱. وارد تنظیمات (Settings) ← برنامه‌ها (Apps) ← مدیریت برنامه‌ها (Manage apps) ← نورا (Nura) شوید.",
        "۲. گزینه «اجرای خودکار» (Autostart / اجرای پس‌زمینه) را روشن کنید.",
        "۳. گزینه «صرفه‌جویی در باتری» (Battery saver) را باز کرده و روی «بدون محدودیت» (No restrictions) قرار دهید.",
        "۴. اختیاری: در نمای برنامه‌های اخیر (Recents)، کارت نورا را نگه دارید و آیکون قفل را بزنید."
    ),
    batteryGeneralTitle = "سایر گوشی‌های اندرویدی (پیکسل، موتورولا، وان‌پلاس، هواوی)",
    batteryGeneralSteps = listOf(
        "۱. صفحه اطلاعات برنامه (App Info) نورا را باز کنید.",
        "۲. در بخش مصرف باتری (App battery usage)، فعالیت در پس‌زمینه را روی «نامحدود» (Unrestricted / Don't optimize) بگذارید.",
        "۳. مطمئن شوید مجوز «آلارم‌ها و یادآوری‌ها» (Alarms & reminders) فعال است."
    ),
    syncSectionTitle = "همگام‌سازی دوطرفه با تقویم گوشی / گوگل",
    syncSectionSubtitle = "همگام‌سازی مستقیم از طریق Calendar Provider اندروید (بدون نیاز به ورود یا اینترنت)؛ بدون اعلان تکراری",
    syncPermissionDeniedNote = "مجوز دسترسی به تقویم اعطا نشده است. برنامه بدون این مجوز نیز به‌صورت کاملاً عادی کار می‌کند.",
    grantCalendarPermissionButton = "اعطای مجوز تقویم",
    selectDeviceCalendarLabel = "تقویم مقصد برای همگام‌سازی را انتخاب کنید:",
    noWritableCalendarsFound = "هیچ تقویم قابل‌ویرایشی روی این گوشی یافت نشد.",
    syncNowButton = "همگام‌سازی اکنون",
    syncingInProgressLabel = "در حال همگام‌سازی...",
    syncSuccessTemplate = "همگام‌سازی انجام شد (ارسال: %1\$s، دریافت: %2\$s، به‌روزرسانی: %3\$s، حذف: %4\$s)",
    dateToolsTitle = "ابزارهای تاریخ",
    jumpToDateTitle = "پرش به تاریخ",
    jumpToDateButton = "برو به تاریخ",
    tabConverter = "تبدیل تاریخ",
    tabDifference = "فاصله دو تاریخ",
    tabAge = "محاسبه سن",
    shamsiToGregorianTitle = "تبدیل شمسی به میلادی",
    gregorianToShamsiTitle = "تبدیل میلادی به شمسی",
    pickShamsiDateButton = "انتخاب تاریخ شمسی",
    gregorianInputLabel = "تاریخ میلادی (YYYY-MM-DD)",
    invalidGregorianDateError = "فرمت تاریخ میلادی معتبر نیست (مثال: 2026-12-10)",
    convertedResultLabel = "نتیجه تبدیل:",
    startDateLabel = "تاریخ شروع",
    endDateLabel = "تاریخ پایان",
    differenceResultSummary = "اختلاف دقیق شمسی:",
    totalDaysLabel = "مجموع روزها:",
    birthDateLabel = "تاریخ تولد (شمسی)",
    ageResultHeader = "سن دقیق شما:",
    ageFutureError = "تاریخ تولد نمی‌تواند در آینده باشد.",
    nextBirthdayLabel = "تا تولد شمسی بعدی:",
    happyBirthdayTodayLabel = "تولدت مبارک! امروز روز تولد شماست",
    daysRemainingSuffix = "روز مانده",
    daysLivedLabel = "کل روزهای سپری‌شده:",
    gregorianBirthDateLabel = "تاریخ تولد میلادی:",
    yearsUnit = "سال",
    monthsUnit = "ماه",
    daysUnit = "روز",
    backupSectionTitle = "پشتیبان‌گیری و بازیابی (فایل JSON)",
    backupSectionSubtitle = "ذخیره محلی تمام یادآوری‌ها و تنظیمات در یک فایل JSON و بازیابی آسان بدون نیاز به اینترنت",
    exportBackupButton = "ذخیره فایل پشتیبان (Export JSON)",
    restoreBackupButton = "بازیابی از فایل (Import JSON)",
    backupExportSuccess = "فایل پشتیبان با موفقیت ذخیره شد.",
    backupRestoreSuccessTemplate = "بازیابی انجام شد (%1\$s یادآوری جدید اضافه شد).",
    backupFailedMessage = "خطا در خواندن یا نوشتن فایل پشتیبان."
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
    themeMenuContentDescription = "Theme mode",
    settingsTitle = "Settings",
    settingsLanguageHeader = "Language",
    settingsLanguagePersian = "فارسی (Persian — RTL)",
    settingsLanguageEnglish = "English (LTR)",
    settingsThemeHeader = "Appearance",
    settingsPersistentNotificationTitle = "Persistent Status-Bar Date Notification",
    settingsPersistentNotificationSubtitle = "Silent ongoing Shamsi & Gregorian date with day-number icon; updates at midnight and automatically re-posts if swiped away on Android 14+",
    notificationPermissionMissingNote = "Notification permission (POST_NOTIFICATIONS) is currently denied.",
    grantNotificationPermissionButton = "Grant Notification Permission",
    settingsExactAlarmStatusGranted = "Exact Alarm permission is active",
    settingsBatteryHelpTitle = "Battery Optimization Help (Samsung & Xiaomi)",
    settingsBatteryHelpSubtitle = "Recommended steps to keep midnight date updates and exact reminders reliable",
    batteryHelpScreenTitle = "Battery Optimization Guide",
    batteryStatusUnrestricted = "Status: Nura is unrestricted by battery optimization (Recommended)",
    batteryStatusOptimized = "Status: Battery optimization is active for Nura (May delay background updates)",
    openBatterySettingsButton = "Open Battery Optimization Settings",
    openAppInfoButton = "Open App Info Settings",
    batterySamsungTitle = "Samsung Devices (One UI)",
    batterySamsungSteps = listOf(
        "1. Open Settings → Apps → Nura.",
        "2. Tap Battery and select 'Unrestricted'.",
        "3. Go to Settings → Device Care → Battery → Background usage limits.",
        "4. Open 'Never auto sleeping apps' and add Nura."
    ),
    batteryXiaomiTitle = "Xiaomi, Redmi & Poco Devices (MIUI / HyperOS)",
    batteryXiaomiSteps = listOf(
        "1. Open Settings → Apps → Manage apps → Nura.",
        "2. Enable 'Autostart' (Background autostart).",
        "3. Tap 'Battery saver' and choose 'No restrictions'.",
        "4. Optional: Long-press Nura in Recents and tap the Lock icon."
    ),
    batteryGeneralTitle = "Standard Android (Pixel, Motorola, OnePlus, Huawei)",
    batteryGeneralSteps = listOf(
        "1. Open App Info for Nura.",
        "2. Tap 'App battery usage' and set background usage to 'Unrestricted'.",
        "3. Confirm 'Alarms & reminders' permission is Allowed."
    ),
    syncSectionTitle = "Two-Way Device & Google Calendar Sync",
    syncSectionSubtitle = "Syncs directly via Android CalendarContract (zero REST API / OAuth) without duplicate alerts",
    syncPermissionDeniedNote = "Calendar permission is not granted. Nura continues to work normally offline without it.",
    grantCalendarPermissionButton = "Grant Calendar Permission",
    selectDeviceCalendarLabel = "Choose device calendar to sync with:",
    noWritableCalendarsFound = "No writable device calendars found on this device.",
    syncNowButton = "Sync Now",
    syncingInProgressLabel = "Syncing...",
    syncSuccessTemplate = "Sync complete (pushed: %1\$s, imported: %2\$s, updated: %3\$s, deleted: %4\$s)",
    dateToolsTitle = "Date Tools",
    jumpToDateTitle = "Jump to Date",
    jumpToDateButton = "Jump",
    tabConverter = "Converter",
    tabDifference = "Difference",
    tabAge = "Age",
    shamsiToGregorianTitle = "Shamsi to Gregorian",
    gregorianToShamsiTitle = "Gregorian to Shamsi",
    pickShamsiDateButton = "Choose Shamsi Date",
    gregorianInputLabel = "Gregorian Date (YYYY-MM-DD)",
    invalidGregorianDateError = "Enter a valid Gregorian date (e.g. 2026-12-10)",
    convertedResultLabel = "Converted result:",
    startDateLabel = "Start Date",
    endDateLabel = "End Date",
    differenceResultSummary = "Exact Shamsi difference:",
    totalDaysLabel = "Total days:",
    birthDateLabel = "Birth Date (Shamsi)",
    ageResultHeader = "Your exact age:",
    ageFutureError = "Birth date cannot be in the future.",
    nextBirthdayLabel = "Next Shamsi birthday:",
    happyBirthdayTodayLabel = "Happy Birthday! Today is your birthday",
    daysRemainingSuffix = "days remaining",
    daysLivedLabel = "Total days lived:",
    gregorianBirthDateLabel = "Gregorian birth date:",
    yearsUnit = "years",
    monthsUnit = "months",
    daysUnit = "days",
    backupSectionTitle = "Local JSON Backup & Restore",
    backupSectionSubtitle = "Export all reminders and settings to a local JSON file and restore offline anytime",
    exportBackupButton = "Export Backup (JSON)",
    restoreBackupButton = "Restore Backup (JSON)",
    backupExportSuccess = "Backup saved successfully.",
    backupRestoreSuccessTemplate = "Restore complete (%1\$s new reminders imported).",
    backupFailedMessage = "Could not read or write the backup file."
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.PERSIAN -> PersianStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { PersianStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }
