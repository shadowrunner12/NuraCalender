package com.nura.calendar

import android.app.Application
import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.reminder.ReminderRepository
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.notifications.ReminderNotificationHelper

class NuraApplication : Application() {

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
    }
}
