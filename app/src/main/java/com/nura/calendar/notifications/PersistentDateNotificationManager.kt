package com.nura.calendar.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.IconCompat
import com.nura.calendar.MainActivity
import com.nura.calendar.R
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

data class PersistentNotificationTexts(
    val dayNumberText: String,
    val titleText: String,
    val subtitleText: String
)

object PersistentDateNotificationManager {

    const val PERSISTENT_CHANNEL_ID = "nura_persistent_date"
    const val PERSISTENT_NOTIFICATION_ID = 1001
    private const val MIDNIGHT_ALARM_REQUEST_CODE = 1002
    private const val DISMISS_REQUEST_CODE = 1003

    fun formatTexts(
        shamsiDate: ShamsiDate,
        gregorianDate: LocalDate = shamsiDate.toLocalDate(),
        language: AppLanguage
    ): PersistentNotificationTexts {
        return PersistentNotificationTexts(
            dayNumberText = PersianFormatters.formatNumber(shamsiDate.day, language),
            titleText = PersianFormatters.formatShamsiFull(shamsiDate, language),
            subtitleText = PersianFormatters.formatGregorianFull(gregorianDate, language)
        )
    }

    fun computeNextMidnightTriggerMillis(
        todayGregorian: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return todayGregorian
            .plusDays(1)
            .atStartOfDay(zoneId)
            .plusSeconds(2)
            .toInstant()
            .toEpochMilli()
    }

    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.PERSIAN) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelName = if (language == AppLanguage.PERSIAN) {
            "نمایش دائمی تاریخ"
        } else {
            "Persistent Date Display"
        }
        val channelDesc = if (language == AppLanguage.PERSIAN) {
            "نمایش بی‌صدای تاریخ شمسی و میلادی در نوار وضعیت"
        } else {
            "Silent ongoing Shamsi and Gregorian date in status bar"
        }
        val channel = NotificationChannel(
            PERSISTENT_CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = channelDesc
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    suspend fun syncWithSettings(context: Context) {
        val settings = SettingsRepository(context).settingsFlow.first()
        if (settings.persistentNotificationEnabled) {
            showNowAndScheduleMidnight(context, settings.language)
        } else {
            cancelAndUnschedule(context)
        }
    }

    fun showNowAndScheduleMidnight(
        context: Context,
        language: AppLanguage
    ) {
        ensureChannel(context, language)
        scheduleMidnightRollover(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val todayGregorian = LocalDate.now()
        val todayShamsi = ShamsiDate.fromLocalDate(todayGregorian)
        val texts = formatTexts(todayShamsi, todayGregorian, language)

        val isNightMode = (context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        val typeface = runCatching {
            ResourcesCompat.getFont(context, R.font.vazirmatn_bold)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        val smallBitmap = createSmallStatusIconBitmap(texts.dayNumberText, typeface)
        val largeBitmap = createLargeTileBitmap(texts.dayNumberText, typeface, isNightMode)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            PERSISTENT_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Android 14+ allows swiping away ongoing notifications; deleteIntent immediately re-posts while enabled
        val dismissIntent = Intent(context, PersistentNotificationReceiver::class.java).apply {
            action = PersistentNotificationReceiver.ACTION_PERSISTENT_DISMISSED
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            DISMISS_REQUEST_CODE,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val accentColor = if (isNightMode) 0xFF7AD0F5.toInt() else 0xFF0A6D94.toInt()

        val builder = NotificationCompat.Builder(context, PERSISTENT_CHANNEL_ID)
            .setSmallIcon(IconCompat.createWithBitmap(smallBitmap))
            .setContentTitle(texts.titleText)
            .setContentText(texts.subtitleText)
            .setColor(accentColor)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setAutoCancel(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPendingIntent)
            .setDeleteIntent(dismissPendingIntent)

        if (language == AppLanguage.PERSIAN) {
            val rlm = "\u200F"
            val remoteViews = android.widget.RemoteViews(
                context.packageName,
                R.layout.notification_persistent_date_rtl
            ).apply {
                setImageViewBitmap(R.id.notif_day_tile, largeBitmap)
                setTextViewText(R.id.notif_title_text, "$rlm${texts.titleText}")
                setTextViewText(R.id.notif_subtitle_text, "$rlm${texts.subtitleText}")
            }
            builder
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(remoteViews)
                .setCustomBigContentView(remoteViews)
        } else {
            builder.setLargeIcon(largeBitmap)
        }

        val notification = builder.build()

        try {
            NotificationManagerCompat.from(context).notify(PERSISTENT_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    fun cancelAndUnschedule(context: Context) {
        NotificationManagerCompat.from(context).cancel(PERSISTENT_NOTIFICATION_ID)
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PersistentNotificationReceiver::class.java).apply {
            action = PersistentNotificationReceiver.ACTION_MIDNIGHT_ROLLOVER
        }
        val existing = PendingIntent.getBroadcast(
            context,
            MIDNIGHT_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            am.cancel(existing)
            existing.cancel()
        }
    }

    fun scheduleMidnightRollover(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAtMillis = computeNextMidnightTriggerMillis(LocalDate.now())
        val intent = Intent(context, PersistentNotificationReceiver::class.java).apply {
            action = PersistentNotificationReceiver.ACTION_MIDNIGHT_ROLLOVER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            MIDNIGHT_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    /**
     * Renders a crisp monochrome alpha bitmap of the Shamsi day number for the status bar icon.
     */
    private fun createSmallStatusIconBitmap(dayText: String, typeface: Typeface): Bitmap {
        val size = 72
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
        }
        val rect = RectF(5f, 7f, size - 5f, size - 5f)
        canvas.drawRoundRect(rect, 14f, 14f, borderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            textSize = if (dayText.length <= 1) 44f else 36f
        }
        val bounds = Rect()
        textPaint.getTextBounds(dayText, 0, dayText.length, bounds)
        val centerY = (size / 2f) - bounds.exactCenterY() + 1f
        canvas.drawText(dayText, size / 2f, centerY, textPaint)
        return bitmap
    }

    /**
     * Renders the rounded calendar day tile shown inside the expanded/collapsed notification shade,
     * adapting automatically to system light/dark mode.
     */
    private fun createLargeTileBitmap(
        dayText: String,
        typeface: Typeface,
        isNightMode: Boolean
    ): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgColor = if (isNightMode) Color.parseColor("#113E56") else Color.parseColor("#0B3B78")
        val frameColor = if (isNightMode) Color.parseColor("#7AD0F5") else Color.parseColor("#FFFFFF")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        val outerRect = RectF(4f, 4f, size - 4f, size - 4f)
        canvas.drawRoundRect(outerRect, 22f, 22f, fillPaint)

        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frameColor
            alpha = if (isNightMode) 180 else 220
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
        }
        val innerRect = RectF(10f, 10f, size - 10f, size - 10f)
        canvas.drawRoundRect(innerRect, 17f, 17f, innerBorderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            textSize = if (dayText.length <= 1) 72f else 62f
        }
        val bounds = Rect()
        textPaint.getTextBounds(dayText, 0, dayText.length, bounds)
        val centerY = (size / 2f) - bounds.exactCenterY()
        canvas.drawText(dayText, size / 2f, centerY, textPaint)
        return bitmap
    }
}
