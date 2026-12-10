package com.nura.calendar.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nura.calendar.MainActivity
import com.nura.calendar.R
import com.nura.calendar.alarms.ReminderActionReceiver
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.settings.AppLanguage

object ReminderNotificationHelper {

    const val REMINDER_CHANNEL_ID = "nura_reminder_alerts"

    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.PERSIAN) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val name = if (language == AppLanguage.PERSIAN) "یادآوری‌های نورا" else "Nura Reminders"
        val descriptionText = if (language == AppLanguage.PERSIAN) {
            "هشدارهای یادآوری و رویدادها"
        } else {
            "Reminder and event alerts"
        }
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = descriptionText
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        reminder: Reminder,
        occurrenceDate: ShamsiDate,
        language: AppLanguage
    ) {
        ensureChannel(context, language)
        if (!hasNotificationPermission(context)) return

        val notificationId = notificationIdForReminder(reminder.id)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_REMINDER_ID, reminder.id)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            reminder.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_SNOOZE
            putExtra(ReminderActionReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderActionReceiver.EXTRA_OCCURRENCE_EPOCH_DAY, occurrenceDate.toEpochDay())
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (reminder.id * 10 + 1).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_DONE
            putExtra(ReminderActionReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderActionReceiver.EXTRA_OCCURRENCE_EPOCH_DAY, occurrenceDate.toEpochDay())
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            (reminder.id * 10 + 2).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeFormatted = PersianFormatters.formatDigits(
            "%02d:%02d".format(java.util.Locale.US, reminder.hour, reminder.minute),
            language
        )
        val dateFormatted = PersianFormatters.formatShamsiDayMonth(occurrenceDate, language)
        val subtitleParts = buildList {
            add("$dateFormatted • $timeFormatted")
            if (reminder.category.isNotBlank()) add(reminder.category)
            if (reminder.location.isNotBlank()) add(reminder.location)
        }
        val subtitle = subtitleParts.joinToString(" | ")
        val bigText = if (reminder.description.isNotBlank()) {
            "$subtitle\n${reminder.description}"
        } else {
            subtitle
        }

        val snoozeLabel = if (language == AppLanguage.PERSIAN) "تعویق (۱۰ دقیقه)" else "Snooze (10m)"
        val doneLabel = if (language == AppLanguage.PERSIAN) "انجام شد" else "Done"

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_reminder)
            .setColor(reminder.color.argbInt)
            .setContentTitle(reminder.title)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, snoozeLabel, snoozePendingIntent)
            .addAction(0, doneLabel, donePendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    fun cancelNotification(context: Context, reminderId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationIdForReminder(reminderId))
    }

    private fun notificationIdForReminder(reminderId: Long): Int =
        20_000 + (reminderId % 100_000).toInt()

    const val EXTRA_OPEN_REMINDER_ID = "extra_open_reminder_id"
}
