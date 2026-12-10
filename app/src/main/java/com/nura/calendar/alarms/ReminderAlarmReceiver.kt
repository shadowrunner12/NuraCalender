package com.nura.calendar.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.db.ReminderEntity
import com.nura.calendar.data.settings.SettingsRepository
import com.nura.calendar.notifications.ReminderNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE_REMINDER) return
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = NuraDatabase.getInstance(context).reminderDao()
                val entity = dao.getReminderById(reminderId) ?: return@launch
                val reminder = entity.toDomain()

                val occEpochDay = intent.getLongExtra(
                    EXTRA_OCCURRENCE_EPOCH_DAY,
                    reminder.anchorEpochDay
                )
                val occurrenceDate = ShamsiDate.fromEpochDay(occEpochDay)
                val settings = SettingsRepository(context).settingsFlow.first()

                ReminderNotificationHelper.showReminderNotification(
                    context = context,
                    reminder = reminder,
                    occurrenceDate = occurrenceDate,
                    language = settings.language
                )

                val now = System.currentTimeMillis()
                val updated = reminder.copy(
                    snoozedUntilEpochMillis = null,
                    lastFiredOccurrenceEpochDay = occEpochDay,
                    updatedAtEpochMillis = now
                )
                dao.updateReminder(ReminderEntity.fromDomain(updated))
                ReminderAlarmScheduler(context).scheduleNextForReminder(updated, now)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE_REMINDER = "com.nura.calendar.action.FIRE_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_OCCURRENCE_EPOCH_DAY = "extra_occurrence_epoch_day"
    }
}
