package com.nura.calendar.data.backup

import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.data.settings.UserSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupSettingsPayload(
    val languageCode: String = AppLanguage.PERSIAN.code,
    val themeModeId: String = AppThemeMode.SYSTEM.id,
    val persistentNotificationEnabled: Boolean = true
)

@Serializable
data class BackupReminderPayload(
    val title: String,
    val category: String = "",
    val shamsiYear: Int,
    val shamsiMonth: Int,
    val shamsiDay: Int,
    val hour: Int,
    val minute: Int,
    val alertOffsetId: String = AlertOffset.AT_TIME.id,
    val repeatId: String = ReminderRepeat.NONE.id,
    val description: String = "",
    val location: String = "",
    val link: String = "",
    val colorId: String = ReminderColor.RED.id,
    val isCompleted: Boolean = false
) {
    fun toDomain(nowEpochMillis: Long): Reminder = Reminder(
        id = 0L,
        title = title.trim(),
        category = category.trim(),
        shamsiYear = shamsiYear,
        shamsiMonth = shamsiMonth,
        shamsiDay = shamsiDay,
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        alertOffset = AlertOffset.fromId(alertOffsetId),
        repeat = ReminderRepeat.fromId(repeatId),
        description = description.trim(),
        location = location.trim(),
        link = link.trim(),
        color = ReminderColor.fromId(colorId),
        isCompleted = isCompleted,
        createdAtEpochMillis = nowEpochMillis,
        updatedAtEpochMillis = nowEpochMillis
    )

    companion object {
        fun fromDomain(reminder: Reminder): BackupReminderPayload = BackupReminderPayload(
            title = reminder.title,
            category = reminder.category,
            shamsiYear = reminder.shamsiYear,
            shamsiMonth = reminder.shamsiMonth,
            shamsiDay = reminder.shamsiDay,
            hour = reminder.hour,
            minute = reminder.minute,
            alertOffsetId = reminder.alertOffset.id,
            repeatId = reminder.repeat.id,
            description = reminder.description,
            location = reminder.location,
            link = reminder.link,
            colorId = reminder.color.id,
            isCompleted = reminder.isCompleted
        )
    }
}

@Serializable
data class NuraBackupFile(
    val schemaVersion: Int = 1,
    val appId: String = "com.nura.calendar",
    val exportedAtEpochMillis: Long,
    val settings: BackupSettingsPayload = BackupSettingsPayload(),
    val reminders: List<BackupReminderPayload> = emptyList()
)

object BackupSerializer {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportToJson(
        reminders: List<Reminder>,
        settings: UserSettings,
        exportedAtEpochMillis: Long = System.currentTimeMillis()
    ): String {
        val payload = NuraBackupFile(
            schemaVersion = 1,
            exportedAtEpochMillis = exportedAtEpochMillis,
            settings = BackupSettingsPayload(
                languageCode = settings.language.code,
                themeModeId = settings.themeMode.id,
                persistentNotificationEnabled = settings.persistentNotificationEnabled
            ),
            reminders = reminders.map { BackupReminderPayload.fromDomain(it) }
        )
        return json.encodeToString(payload)
    }

    fun parseFromJson(rawJson: String): Result<NuraBackupFile> = runCatching {
        val parsed = json.decodeFromString<NuraBackupFile>(rawJson)
        require(parsed.schemaVersion >= 1) { "Unsupported backup schemaVersion: ${parsed.schemaVersion}" }
        parsed
    }

    fun reminderDedupKey(reminder: Reminder): String =
        "${reminder.title.trim().lowercase()}|${reminder.shamsiYear}-${reminder.shamsiMonth}-${reminder.shamsiDay}|${reminder.hour}:${reminder.minute}|${reminder.repeat.id}"
}
