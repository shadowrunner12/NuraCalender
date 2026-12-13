package com.nura.calendar

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.reminder.ReminderRepository
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.notifications.PersistentDateNotificationManager
import com.nura.calendar.notifications.ReminderNotificationHelper
import com.nura.calendar.sync.DeviceCalendarSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NuraApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: NuraDatabase
        private set

    lateinit var occasionRepository: OccasionRepository
        private set

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var alarmScheduler: ReminderAlarmScheduler
        private set

    lateinit var calendarSyncManager: DeviceCalendarSyncManager
        private set

    lateinit var reminderRepository: ReminderRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NuraDatabase.getInstance(this)
        occasionRepository = OccasionRepository(this)
        settingsRepository = SettingsRepository(this)
        alarmScheduler = ReminderAlarmScheduler(this)
        calendarSyncManager = DeviceCalendarSyncManager(
            context = this,
            reminderDao = database.reminderDao(),
            syncDao = database.calendarSyncDao(),
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler
        )
        reminderRepository = ReminderRepository(
            reminderDao = database.reminderDao(),
            alarmScheduler = alarmScheduler,
            syncManagerProvider = { calendarSyncManager },
            onRemindersChanged = {
                com.nura.calendar.widget.NuraCalendarWidget.refreshAll(this@NuraApplication)
            }
        )
        ReminderNotificationHelper.ensureChannel(this)
        PersistentDateNotificationManager.ensureChannel(this)

        appScope.launch {
            PersistentDateNotificationManager.syncWithSettings(this@NuraApplication)
            com.nura.calendar.widget.NuraCalendarWidget.refreshAll(this@NuraApplication)
            calendarSyncManager.syncIfEnabled()
        }

        registerComponentCallbacks(object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) {
                appScope.launch {
                    PersistentDateNotificationManager.syncWithSettings(this@NuraApplication)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onLowMemory() = Unit

            override fun onTrimMemory(level: Int) = Unit
        })
    }
}
