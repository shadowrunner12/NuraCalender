package com.nura.calendar

import android.app.Application
import android.content.ComponentCallbacks
import android.content.res.Configuration
import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.reminder.ReminderRepository
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.notifications.PersistentDateNotificationManager
import com.nura.calendar.notifications.ReminderNotificationHelper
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

    lateinit var reminderRepository: ReminderRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NuraDatabase.getInstance(this)
        occasionRepository = OccasionRepository(this)
        settingsRepository = SettingsRepository(this)
        alarmScheduler = ReminderAlarmScheduler(this)
        reminderRepository = ReminderRepository(
            reminderDao = database.reminderDao(),
            alarmScheduler = alarmScheduler
        )
        ReminderNotificationHelper.ensureChannel(this)
        PersistentDateNotificationManager.ensureChannel(this)

        appScope.launch {
            PersistentDateNotificationManager.syncWithSettings(this@NuraApplication)
        }

        // Keep persistent notification icon tile synchronized with system light/dark mode transitions
        registerComponentCallbacks(object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                appScope.launch {
                    PersistentDateNotificationManager.syncWithSettings(this@NuraApplication)
                }
            }

            override fun onLowMemory() = Unit
        })
    }
}
