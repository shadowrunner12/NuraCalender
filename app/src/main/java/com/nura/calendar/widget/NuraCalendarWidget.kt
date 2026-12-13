package com.nura.calendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.nura.calendar.MainActivity
import com.nura.calendar.core.calendar.PersianFormatters
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.core.reminder.ReminderOccurrenceCalculator
import com.nura.calendar.data.db.NuraDatabase
import com.nura.calendar.data.occasions.OccasionRepository
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.Locale

private data class WidgetSnapshot(
    val language: AppLanguage,
    val dayNumber: String,
    val shamsiFull: String,
    val gregorianFull: String,
    val isHolidayOrFriday: Boolean,
    val primaryOccasion: String?,
    val todayReminders: List<String>
)

class NuraCalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = SettingsRepository(context).settingsFlow.first()
        val language = settings.language
        val todayGregorian = LocalDate.now()
        val todayShamsi = ShamsiDate.fromLocalDate(todayGregorian)

        val occasionsRepo = OccasionRepository(context)
        val occasions = occasionsRepo.getOccasionsForDate(todayShamsi)
        val isHoliday = todayShamsi.weekday.isFriday || occasions.any { it.isHoliday }
        val primaryOccasion = occasions.firstOrNull { it.isHoliday }?.localizedTitle(language)
            ?: occasions.firstOrNull()?.localizedTitle(language)

        val reminders = runCatching {
            NuraDatabase.getInstance(context)
                .reminderDao()
                .getAllReminders()
                .map { it.toDomain() }
                .filter { !it.isCompleted && ReminderOccurrenceCalculator.occursOnDate(it, todayShamsi) }
                .sortedWith(compareBy({ it.hour }, { it.minute }))
                .take(2)
                .map { r ->
                    val time = PersianFormatters.formatDigits(
                        String.format(Locale.US, "%02d:%02d", r.hour, r.minute),
                        language
                    )
                    "$time  ${r.title}"
                }
        }.getOrDefault(emptyList())

        val snapshot = WidgetSnapshot(
            language = language,
            dayNumber = PersianFormatters.formatNumber(todayShamsi.day, language),
            shamsiFull = PersianFormatters.formatShamsiFull(todayShamsi, language),
            gregorianFull = PersianFormatters.formatGregorianFull(todayGregorian, language),
            isHolidayOrFriday = isHoliday,
            primaryOccasion = primaryOccasion,
            todayReminders = reminders
        )

        provideContent {
            WidgetContent(snapshot)
        }
    }

    @Composable
    private fun WidgetContent(snapshot: WidgetSnapshot) {
        val containerBg = ColorProvider(Color(0xFF0A6D94))
        val badgeBg = ColorProvider(Color(0xFF064C69))
        val white = ColorProvider(Color.White)
        val softWhite = ColorProvider(Color(0xFFD9EEF7))
        val holidayRed = ColorProvider(Color(0xFFFF9A9A))
        val amber = ColorProvider(Color(0xFFFFD54F))

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(containerBg)
                .cornerRadius(18.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = GlanceModifier
                        .background(badgeBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = snapshot.dayNumber,
                        style = TextStyle(
                            color = if (snapshot.isHolidayOrFriday) holidayRed else amber,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(12.dp))

                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snapshot.shamsiFull,
                        style = TextStyle(
                            color = if (snapshot.isHolidayOrFriday) holidayRed else white,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = snapshot.gregorianFull,
                        style = TextStyle(
                            color = softWhite,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            if (!snapshot.primaryOccasion.isNullOrBlank()) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = snapshot.primaryOccasion,
                    style = TextStyle(
                        color = if (snapshot.isHolidayOrFriday) holidayRed else softWhite,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }

            if (snapshot.todayReminders.isNotEmpty()) {
                Spacer(modifier = GlanceModifier.height(6.dp))
                snapshot.todayReminders.forEach { line ->
                    Text(
                        text = "• $line",
                        style = TextStyle(
                            color = white,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            } else {
                Spacer(modifier = GlanceModifier.height(6.dp))
                val emptyText = if (snapshot.language == AppLanguage.PERSIAN) {
                    "نورا — یادآوری‌ای برای امروز نیست"
                } else {
                    "Nura — No reminders today"
                }
                Text(
                    text = emptyText,
                    style = TextStyle(
                        color = softWhite,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                NuraCalendarWidget().updateAll(context)
            }
        }
    }
}

class NuraCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NuraCalendarWidget()
}
