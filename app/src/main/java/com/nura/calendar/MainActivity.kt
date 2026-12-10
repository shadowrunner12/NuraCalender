package com.nura.calendar

import android.Manifest
import android.os.Build
import android.os.Bundle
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
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.notifications.ReminderNotificationHelper
import com.nura.calendar.ui.calendar.CalendarMainScreen
import com.nura.calendar.ui.calendar.CalendarViewModel
import com.nura.calendar.ui.reminder.ReminderFormScreen
import com.nura.calendar.ui.reminder.RemindersListScreen
import com.nura.calendar.ui.theme.NuraTheme
import com.nura.calendar.ui.theme.isNuraDarkTheme

private sealed interface NuraDestination {
    data object Calendar : NuraDestination
    data object AllReminders : NuraDestination
    data class ReminderForm(
        val prefilledDate: ShamsiDate,
        val existingReminder: Reminder? = null,
        val returnToAllReminders: Boolean = false
    ) : NuraDestination
}

class MainActivity : ComponentActivity() {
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

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = {}
            )

            // Refresh exact-alarm capability when returning from system settings
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        calendarViewModel.refreshExactAlarmCapability()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Open target reminder if launched from a fired reminder notification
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
                            onToggleLanguage = calendarViewModel::toggleLanguage,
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
                                    !ReminderNotificationHelper.hasNotificationPermission(this@MainActivity)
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
