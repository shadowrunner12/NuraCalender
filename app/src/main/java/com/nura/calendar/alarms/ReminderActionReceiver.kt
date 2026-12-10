package com.nura.calendar.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.db.ReminderEntity
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.notifications.ReminderNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = NuraDatabase.getInstance(context).reminderDao()
                val entity = dao.getReminderById(reminderId) ?: return@launch
                val reminder = entity.toDomain()
                val now = System.currentTimeMillis()
                val scheduler = ReminderAlarmScheduler(context)

                when (action) {
                    ACTION_SNOOZE -> {
                        ReminderNotificationHelper.cancelNotification(context, reminderId)
                        val snoozeUntil = now + SNOOZE_DURATION_MILLIS
                        val snoozed = reminder.copy(
                            snoozedUntilEpochMillis = snoozeUntil,
                            updatedAtEpochMillis = now
                        )
                        dao.updateReminder(ReminderEntity.fromDomain(snoozed))
                        scheduler.scheduleNextForReminder(snoozed, now)
                    }

                    ACTION_DONE -> {
                        ReminderNotificationHelper.cancelNotification(context, reminderId)
                        val occEpochDay = intent.getLongExtra(
                            EXTRA_OCCURRENCE_EPOCH_DAY,
                            reminder.anchorEpochDay
                        )
                        val completed = if (reminder.repeat == ReminderRepeat.NONE) {
                            reminder.copy(
                                isCompleted = true,
                                snoozedUntilEpochMillis = null,
                                lastCompletedOccurrenceEpochDay = occEpochDay,
                                updatedAtEpochMillis = now
                            )
                        } else {
                            reminder.copy(
                                snoozedUntilEpochMillis = null,
                                lastCompletedOccurrenceEpochDay = maxOf(
                                    occEpochDay,
                                    reminder.lastCompletedOccurrenceEpochDay ?: Long.MIN_VALUE
                                ),
                                updatedAtEpochMillis = now
                            )
                        }
                        dao.updateReminder(ReminderEntity.fromDomain(completed))
                        scheduler.scheduleNextForReminder(completed, now)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SNOOZE = "com.nura.calendar.action.REMINDER_SNOOZE"
        const val ACTION_DONE = "com.nura.calendar.action.REMINDER_DONE"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_OCCURRENCE_EPOCH_DAY = "extra_occurrence_epoch_day"
        private const val SNOOZE_DURATION_MILLIS = 10 * 60 * 1_000L
    }
}
