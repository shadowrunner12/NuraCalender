package com.nura.calendar

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.backup.BackupSerializer
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.notifications.PersistentDateNotificationManager
import com.nura.calendar.notifications.ReminderNotificationHelper
import com.nura.calendar.sync.DeviceCalendarInfo
import com.nura.calendar.ui.calendar.CalendarMainScreen
import com.nura.calendar.ui.calendar.CalendarViewModel
import com.nura.calendar.ui.i18n.stringsForLanguage
import com.nura.calendar.ui.reminder.ReminderFormScreen
import com.nura.calendar.ui.reminder.RemindersListScreen
import com.nura.calendar.ui.settings.BatteryOptimizationHelpScreen
import com.nura.calendar.ui.settings.SettingsScreen
import com.nura.calendar.ui.theme.NuraTheme
import com.nura.calendar.ui.theme.isNuraDarkTheme
import com.nura.calendar.ui.tools.DateToolsScreen
import com.nura.calendar.widget.NuraCalendarWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface NuraDestination {
    data object Calendar : NuraDestination
    data object AllReminders : NuraDestination
    data object DateTools : NuraDestination
    data object Settings : NuraDestination
    data object BatteryHelp : NuraDestination
    data class ReminderForm(
        val prefilledDate: ShamsiDate,
        val existingReminder: Reminder? = null,
        val returnToAllReminders: Boolean = false
    ) : NuraDestination
}

class MainActivity : ComponentActivity() {

    private fun isIgnoringBatteryOpt(): Boolean {
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun openAppNotificationOrDetailsSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
        }
        runCatching { startActivity(intent) }
    }

    private fun openBatteryOptimizationSettings() {
        val directIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        if (runCatching { startActivity(directIntent) }.isFailure) {
            openAppDetailsSettings()
        }
    }

    private fun openAppDetailsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        runCatching { startActivity(intent) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val app = application as NuraApplication
        val openReminderId = intent?.getLongExtra(
            ReminderNotificationHelper.EXTRA_OPEN_REMINDER_ID,
            -1L
        ) ?: -1L

        setContent {
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModel.Factory(
                    occasionRepository = app.occasionRepository,
                    settingsRepository = app.settingsRepository,
                    reminderRepository = app.reminderRepository,
                    alarmScheduler = app.alarmScheduler
                )
            )
            val uiState by calendarViewModel.uiState.collectAsStateWithLifecycle()
            var destination by remember { mutableStateOf<NuraDestination>(NuraDestination.Calendar) }
            val scope = rememberCoroutineScope()

            var hasNotifPermission by remember {
                mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(this@MainActivity))
            }
            var hasCalendarPermission by remember {
                mutableStateOf(app.calendarSyncManager.hasCalendarPermissions())
            }
            var availableCalendars by remember {
                mutableStateOf<List<DeviceCalendarInfo>>(emptyList())
            }
            var isSyncing by remember { mutableStateOf(false) }
            var lastSyncMessage by remember { mutableStateOf<String?>(null) }
            var backupStatusMessage by remember { mutableStateOf<String?>(null) }
            var isBatteryUnrestricted by remember {
                mutableStateOf(isIgnoringBatteryOpt())
            }
            var promptedInitialNotifPermission by rememberSaveable { mutableStateOf(false) }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasNotifPermission = granted ||
                    ReminderNotificationHelper.hasNotificationPermission(this@MainActivity)
                if (hasNotifPermission) {
                    scope.launch {
                        PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                    }
                }
            }

            val calendarPermissionsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                hasCalendarPermission = app.calendarSyncManager.hasCalendarPermissions()
                if (hasCalendarPermission) {
                    scope.launch {
                        val cals = app.calendarSyncManager.listWritableCalendars()
                        availableCalendars = cals
                        if (uiState.settings.selectedDeviceCalendarId == null && cals.isNotEmpty()) {
                            calendarViewModel.setCalendarSyncConfig(
                                enabled = true,
                                calendarId = cals.first().id
                            ) {
                                app.calendarSyncManager.syncIfEnabled()
                            }
                        } else {
                            app.calendarSyncManager.syncIfEnabled()
                        }
                    }
                }
            }

            val exportBackupLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                scope.launch {
                    val str = stringsForLanguage(uiState.settings.language)
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            val reminders = app.reminderRepository.getAllRemindersSnapshot()
                            val jsonText = BackupSerializer.exportToJson(reminders, uiState.settings)
                            contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(jsonText.toByteArray(Charsets.UTF_8))
                            } ?: error("Null OutputStream")
                        }.isSuccess
                    }
                    backupStatusMessage = if (ok) str.backupExportSuccess else str.backupFailedMessage
                }
            }

            val restoreBackupLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                scope.launch {
                    val lang = uiState.settings.language
                    val str = stringsForLanguage(lang)
                    val importedCount = withContext(Dispatchers.IO) {
                        runCatching {
                            val raw = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                                it.readText()
                            } ?: error("Null InputStream")
                            val backup = BackupSerializer.parseFromJson(raw).getOrThrow()
                            val now = System.currentTimeMillis()
                            val domainReminders = backup.reminders.map { it.toDomain(now) }
                            val added = app.reminderRepository.importNonDuplicateReminders(domainReminders)

                            // Restore visual & notification preferences
                            app.settingsRepository.setLanguage(AppLanguage.fromCode(backup.settings.languageCode))
                            app.settingsRepository.setThemeMode(AppThemeMode.fromId(backup.settings.themeModeId))
                            app.settingsRepository.setPersistentNotificationEnabled(
                                backup.settings.persistentNotificationEnabled
                            )
                            PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                            NuraCalendarWidget.refreshAll(this@MainActivity)
                            added
                        }.getOrNull()
                    }
                    backupStatusMessage = if (importedCount != null) {
                        String.format(
                            str.backupRestoreSuccessTemplate,
                            PersianFormatters.formatNumber(importedCount, lang)
                        )
                    } else {
                        str.backupFailedMessage
                    }
                }
            }

            LaunchedEffect(hasCalendarPermission) {
                if (hasCalendarPermission) {
                    availableCalendars = app.calendarSyncManager.listWritableCalendars()
                }
            }

            LaunchedEffect(uiState.settings.persistentNotificationEnabled) {
                if (uiState.settings.persistentNotificationEnabled) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !hasNotifPermission &&
                        !promptedInitialNotifPermission
                    ) {
                        promptedInitialNotifPermission = true
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else if (hasNotifPermission) {
                        PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                    }
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        calendarViewModel.refreshExactAlarmCapability()
                        hasNotifPermission =
                            ReminderNotificationHelper.hasNotificationPermission(this@MainActivity)
                        hasCalendarPermission = app.calendarSyncManager.hasCalendarPermissions()
                        isBatteryUnrestricted = isIgnoringBatteryOpt()
                        scope.launch {
                            PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                            NuraCalendarWidget.refreshAll(this@MainActivity)
                            if (hasCalendarPermission) {
                                availableCalendars = app.calendarSyncManager.listWritableCalendars()
                                app.calendarSyncManager.syncIfEnabled()
                            }
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(openReminderId, uiState.allReminders) {
                if (openReminderId > 0L && destination == NuraDestination.Calendar) {
                    val target = uiState.allReminders.firstOrNull { it.id == openReminderId }
                    if (target != null) {
                        destination = NuraDestination.ReminderForm(
                            prefilledDate = target.anchorShamsiDate,
                            existingReminder = target
                        )
                        intent?.removeExtra(ReminderNotificationHelper.EXTRA_OPEN_REMINDER_ID)
                    }
                }
            }

            NuraTheme(
                language = uiState.settings.language,
                themeMode = uiState.settings.themeMode
            ) {
                val isDark = isNuraDarkTheme(uiState.settings.themeMode)

                when (val current = destination) {
                    NuraDestination.Calendar -> {
                        CalendarMainScreen(
                            uiState = uiState,
                            buildMonthGrid = { ym ->
                                calendarViewModel.buildMonthGrid(
                                    yearMonth = ym,
                                    today = uiState.today,
                                    selectedDate = uiState.selectedDate,
                                    allReminders = uiState.allReminders
                                )
                            },
                            onSelectDate = calendarViewModel::selectDate,
                            onMonthChanged = calendarViewModel::onMonthChanged,
                            onGoToToday = calendarViewModel::goToToday,
                            onToggleLanguage = {
                                calendarViewModel.toggleLanguage {
                                    PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                                    NuraCalendarWidget.refreshAll(this@MainActivity)
                                }
                            },
                            onSetThemeMode = calendarViewModel::setThemeMode,
                            onDayLongPress = { date ->
                                destination = NuraDestination.ReminderForm(
                                    prefilledDate = date,
                                    existingReminder = null
                                )
                            },
                            onAddReminderForSelectedDay = {
                                destination = NuraDestination.ReminderForm(
                                    prefilledDate = uiState.selectedDate,
                                    existingReminder = null
                                )
                            },
                            onOpenAllReminders = {
                                destination = NuraDestination.AllReminders
                            },
                            onOpenDateTools = {
                                destination = NuraDestination.DateTools
                            },
                            onOpenSettings = {
                                destination = NuraDestination.Settings
                            },
                            onEditReminder = { reminder ->
                                destination = NuraDestination.ReminderForm(
                                    prefilledDate = reminder.anchorShamsiDate,
                                    existingReminder = reminder
                                )
                            },
                            onToggleReminderCompleted = calendarViewModel::toggleReminderCompleted
                        )
                    }

                    NuraDestination.AllReminders -> {
                        BackHandler {
                            calendarViewModel.setSearchQuery("")
                            destination = NuraDestination.Calendar
                        }
                        RemindersListScreen(
                            reminders = uiState.searchedReminders,
                            searchQuery = uiState.searchQuery,
                            isDarkTheme = isDark,
                            onSearchQueryChange = calendarViewModel::setSearchQuery,
                            onAddReminder = {
                                destination = NuraDestination.ReminderForm(
                                    prefilledDate = uiState.selectedDate,
                                    existingReminder = null,
                                    returnToAllReminders = true
                                )
                            },
                            onEditReminder = { reminder ->
                                destination = NuraDestination.ReminderForm(
                                    prefilledDate = reminder.anchorShamsiDate,
                                    existingReminder = reminder,
                                    returnToAllReminders = true
                                )
                            },
                            onToggleCompleted = calendarViewModel::toggleReminderCompleted,
                            onDeleteReminder = { id -> calendarViewModel.deleteReminder(id) },
                            onBack = {
                                calendarViewModel.setSearchQuery("")
                                destination = NuraDestination.Calendar
                            }
                        )
                    }

                    NuraDestination.DateTools -> {
                        BackHandler { destination = NuraDestination.Calendar }
                        DateToolsScreen(
                            today = uiState.today,
                            isDarkTheme = isDark,
                            onJumpToDateOnCalendar = { targetDate ->
                                calendarViewModel.selectDate(targetDate)
                                destination = NuraDestination.Calendar
                            },
                            onBack = { destination = NuraDestination.Calendar }
                        )
                    }

                    NuraDestination.Settings -> {
                        BackHandler { destination = NuraDestination.Calendar }
                        SettingsScreen(
                            settings = uiState.settings,
                            hasNotificationPermission = hasNotifPermission,
                            canScheduleExactAlarms = uiState.canScheduleExactAlarms,
                            hasCalendarPermission = hasCalendarPermission,
                            availableCalendars = availableCalendars,
                            isSyncing = isSyncing,
                            lastSyncMessage = lastSyncMessage,
                            backupStatusMessage = backupStatusMessage,
                            isDarkTheme = isDark,
                            onSetLanguage = { lang ->
                                calendarViewModel.setLanguage(lang) {
                                    PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                                    NuraCalendarWidget.refreshAll(this@MainActivity)
                                }
                            },
                            onSetThemeMode = calendarViewModel::setThemeMode,
                            onSetPersistentNotification = { enabled ->
                                if (enabled &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !hasNotifPermission
                                ) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }
                                calendarViewModel.setPersistentNotificationEnabled(enabled) {
                                    PersistentDateNotificationManager.syncWithSettings(this@MainActivity)
                                }
                            },
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    } else {
                                        openAppNotificationOrDetailsSettings()
                                    }
                                } else {
                                    openAppNotificationOrDetailsSettings()
                                }
                            },
                            onRequestExactAlarmPermission = {
                                app.alarmScheduler.buildExactAlarmPermissionIntent()?.let { intent ->
                                    runCatching { startActivity(intent) }
                                }
                            },
                            onRequestCalendarPermission = {
                                calendarPermissionsLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.READ_CALENDAR,
                                        Manifest.permission.WRITE_CALENDAR
                                    )
                                )
                            },
                            onSetCalendarSyncConfig = { enabled, calId ->
                                calendarViewModel.setCalendarSyncConfig(enabled, calId) {
                                    if (enabled && calId != null && app.calendarSyncManager.hasCalendarPermissions()) {
                                        app.calendarSyncManager.syncIfEnabled()
                                    }
                                }
                            },
                            onSyncNow = {
                                scope.launch {
                                    isSyncing = true
                                    try {
                                        val summary = app.calendarSyncManager.syncIfEnabled()
                                        val lang = uiState.settings.language
                                        val str = stringsForLanguage(lang)
                                        if (summary.skippedReason == null) {
                                            lastSyncMessage = String.format(
                                                str.syncSuccessTemplate,
                                                PersianFormatters.formatNumber(summary.pushedToProvider, lang),
                                                PersianFormatters.formatNumber(summary.importedFromProvider, lang),
                                                PersianFormatters.formatNumber(summary.updatedFromProvider, lang),
                                                PersianFormatters.formatNumber(summary.deletedCount, lang)
                                            )
                                        }
                                    } finally {
                                        isSyncing = false
                                    }
                                }
                            },
                            onExportBackup = {
                                val fileName = "nura-backup-${uiState.today.formatIso()}.json"
                                exportBackupLauncher.launch(fileName)
                            },
                            onRestoreBackup = {
                                restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onOpenBatteryHelp = {
                                destination = NuraDestination.BatteryHelp
                            },
                            onBack = { destination = NuraDestination.Calendar }
                        )
                    }

                    NuraDestination.BatteryHelp -> {
                        BackHandler { destination = NuraDestination.Settings }
                        BatteryOptimizationHelpScreen(
                            isIgnoringBatteryOptimizations = isBatteryUnrestricted,
                            isDarkTheme = isDark,
                            onOpenBatterySettings = ::openBatteryOptimizationSettings,
                            onOpenAppInfo = ::openAppDetailsSettings,
                            onBack = { destination = NuraDestination.Settings }
                        )
                    }

                    is NuraDestination.ReminderForm -> {
                        val backTarget = if (current.returnToAllReminders) {
                            NuraDestination.AllReminders
                        } else {
                            NuraDestination.Calendar
                        }
                        BackHandler { destination = backTarget }

                        ReminderFormScreen(
                            initialDate = current.prefilledDate,
                            existingReminder = current.existingReminder,
                            canScheduleExactAlarms = uiState.canScheduleExactAlarms,
                            isDarkTheme = isDark,
                            onRequestExactAlarmPermission = {
                                app.alarmScheduler.buildExactAlarmPermissionIntent()?.let { intent ->
                                    runCatching { startActivity(intent) }
                                }
                            },
                            onSave = { reminder ->
                                if (reminder.alertOffset.isEnabled &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !hasNotifPermission
                                ) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }
                                calendarViewModel.saveReminder(reminder) {
                                    destination = backTarget
                                }
                            },
                            onDelete = if (current.existingReminder != null) {
                                { id ->
                                    calendarViewModel.deleteReminder(id) {
                                        destination = backTarget
                                    }
                                }
                            } else null,
                            onCancel = { destination = backTarget }
                        )
                    }
                }
            }
        }
    }
}
