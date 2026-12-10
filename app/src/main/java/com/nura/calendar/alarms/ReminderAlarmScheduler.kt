package com.nura.calendar.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.nura.calendar.core.reminder.ReminderOccurrenceCalculator
import com.nura.calendar.data.reminder.Reminder

class ReminderAlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        val am = alarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun buildExactAlarmPermissionIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            null
        }
    }

    fun scheduleNextForReminder(
        reminder: Reminder,
        nowEpochMillis: Long = System.currentTimeMillis()
    ) {
        val am = alarmManager ?: return
        val next = ReminderOccurrenceCalculator.computeNextAlarm(
            reminder = reminder,
            nowEpochMillis = nowEpochMillis
        )
        if (next == null) {
            cancelForReminder(reminder.id)
            return
        }

        val pendingIntent = buildAlarmPendingIntent(
            reminderId = reminder.id,
            occurrenceEpochDay = next.occurrenceDate.toEpochDay()
        )

        if (canScheduleExactAlarms()) {
            try {
                am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    next.triggerAtEpochMillis,
                    pendingIntent
                )
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    next.triggerAtEpochMillis,
                    pendingIntent
                )
            }
        } else {
            am.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                next.triggerAtEpochMillis,
                pendingIntent
            )
        }
    }

    fun cancelForReminder(reminderId: Long) {
        val am = alarmManager ?: return
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ReminderAlarmReceiver.ACTION_FIRE_REMINDER
        }
        val existing = PendingIntent.getBroadcast(
            context,
            requestCodeForReminder(reminderId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            am.cancel(existing)
            existing.cancel()
        }
    }

    fun rescheduleAll(
        reminders: List<Reminder>,
        nowEpochMillis: Long = System.currentTimeMillis()
    ) {
        for (reminder in reminders) {
            scheduleNextForReminder(reminder, nowEpochMillis)
        }
    }

    private fun buildAlarmPendingIntent(
        reminderId: Long,
        occurrenceEpochDay: Long
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ReminderAlarmReceiver.ACTION_FIRE_REMINDER
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderAlarmReceiver.EXTRA_OCCURRENCE_EPOCH_DAY, occurrenceEpochDay)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeForReminder(reminderId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCodeForReminder(reminderId: Long): Int =
        50_000 + (reminderId % 100_000).toInt()
}
