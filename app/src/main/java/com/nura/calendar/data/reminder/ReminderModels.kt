package com.nura.calendar.data.reminder

import androidx.compose.ui.graphics.Color
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.ui.theme.ReminderBlue
import com.nura.calendar.ui.theme.ReminderGreen
import com.nura.calendar.ui.theme.ReminderRed
import com.nura.calendar.ui.theme.ReminderYellow

enum class ReminderColor(val id: String, val composeColor: Color, val argbInt: Int) {
    RED("RED", ReminderRed, 0xFFE53935.toInt()),
    GREEN("GREEN", ReminderGreen, 0xFF2E7D32.toInt()),
    YELLOW("YELLOW", ReminderYellow, 0xFFF9A825.toInt()),
    BLUE("BLUE", ReminderBlue, 0xFF1E88E5.toInt());

    companion object {
        fun fromId(id: String?): ReminderColor =
            entries.firstOrNull { it.id == id } ?: RED
    }
}

enum class ReminderRepeat(val id: String) {
    NONE("NONE"),
    DAILY("DAILY"),
    WEEKLY("WEEKLY"),
    SHAMSI_MONTHLY("SHAMSI_MONTHLY"),
    SHAMSI_YEARLY("SHAMSI_YEARLY");

    companion object {
        fun fromId(id: String?): ReminderRepeat =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class AlertOffset(val id: String, val minutesBefore: Int) {
    AT_TIME("AT_TIME", 0),
    MINUTES_5("MINUTES_5", 5),
    MINUTES_15("MINUTES_15", 15),
    MINUTES_30("MINUTES_30", 30),
    HOURS_1("HOURS_1", 60),
    DAYS_1("DAYS_1", 1440),
    NONE("NONE", -1);

    val isEnabled: Boolean
        get() = minutesBefore >= 0

    companion object {
        fun fromId(id: String?): AlertOffset =
            entries.firstOrNull { it.id == id } ?: AT_TIME
    }
}

data class Reminder(
    val id: Long = 0L,
    val title: String,
    val category: String = "",
    val shamsiYear: Int,
    val shamsiMonth: Int,
    val shamsiDay: Int,
    val hour: Int,
    val minute: Int,
    val alertOffset: AlertOffset = AlertOffset.AT_TIME,
    val repeat: ReminderRepeat = ReminderRepeat.NONE,
    val description: String = "",
    val location: String = "",
    val link: String = "",
    val color: ReminderColor = ReminderColor.RED,
    val isCompleted: Boolean = false,
    val snoozedUntilEpochMillis: Long? = null,
    val lastFiredOccurrenceEpochDay: Long? = null,
    val lastCompletedOccurrenceEpochDay: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
) {
    val anchorShamsiDate: ShamsiDate
        get() = ShamsiDate(shamsiYear, shamsiMonth, shamsiDay)

    val anchorEpochDay: Long
        get() = anchorShamsiDate.toEpochDay()
}
