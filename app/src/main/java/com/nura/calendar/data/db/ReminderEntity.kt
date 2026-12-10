package com.nura.calendar.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat

@Entity(
    tableName = "reminders",
    indices = [
        Index(value = ["anchorEpochDay"]),
        Index(value = ["shamsiYear", "shamsiMonth", "shamsiDay"])
    ]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val category: String,
    val shamsiYear: Int,
    val shamsiMonth: Int,
    val shamsiDay: Int,
    val anchorEpochDay: Long,
    val hour: Int,
    val minute: Int,
    val alertOffsetId: String,
    val repeatId: String,
    val description: String,
    val location: String,
    val link: String,
    val colorId: String,
    val isCompleted: Boolean,
    val snoozedUntilEpochMillis: Long?,
    val lastFiredOccurrenceEpochDay: Long?,
    val lastCompletedOccurrenceEpochDay: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    fun toDomain(): Reminder = Reminder(
        id = id,
        title = title,
        category = category,
        shamsiYear = shamsiYear,
        shamsiMonth = shamsiMonth,
        shamsiDay = shamsiDay,
        hour = hour,
        minute = minute,
        alertOffset = AlertOffset.fromId(alertOffsetId),
        repeat = ReminderRepeat.fromId(repeatId),
        description = description,
        location = location,
        link = link,
        color = ReminderColor.fromId(colorId),
        isCompleted = isCompleted,
        snoozedUntilEpochMillis = snoozedUntilEpochMillis,
        lastFiredOccurrenceEpochDay = lastFiredOccurrenceEpochDay,
        lastCompletedOccurrenceEpochDay = lastCompletedOccurrenceEpochDay,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    companion object {
        fun fromDomain(reminder: Reminder): ReminderEntity = ReminderEntity(
            id = reminder.id,
            title = reminder.title.trim(),
            category = reminder.category.trim(),
            shamsiYear = reminder.shamsiYear,
            shamsiMonth = reminder.shamsiMonth,
            shamsiDay = reminder.shamsiDay,
            anchorEpochDay = reminder.anchorEpochDay,
            hour = reminder.hour,
            minute = reminder.minute,
            alertOffsetId = reminder.alertOffset.id,
            repeatId = reminder.repeat.id,
            description = reminder.description.trim(),
            location = reminder.location.trim(),
            link = reminder.link.trim(),
            colorId = reminder.color.id,
            isCompleted = reminder.isCompleted,
            snoozedUntilEpochMillis = reminder.snoozedUntilEpochMillis,
            lastFiredOccurrenceEpochDay = reminder.lastFiredOccurrenceEpochDay,
            lastCompletedOccurrenceEpochDay = reminder.lastCompletedOccurrenceEpochDay,
            createdAtEpochMillis = reminder.createdAtEpochMillis,
            updatedAtEpochMillis = reminder.updatedAtEpochMillis
        )
    }
}
