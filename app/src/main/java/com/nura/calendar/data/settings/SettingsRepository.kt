package com.nura.calendar.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(val code: String) {
    PERSIAN("fa"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: PERSIAN
    }
}

enum class AppThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.PERSIAN,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val persistentNotificationEnabled: Boolean = true,
    val calendarSyncEnabled: Boolean = false,
    val selectedDeviceCalendarId: Long? = null
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nura_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("app_theme_mode")
        val PERSISTENT_NOTIFICATION = booleanPreferencesKey("persistent_notification_enabled")
        val CALENDAR_SYNC_ENABLED = booleanPreferencesKey("calendar_sync_enabled")
        val SELECTED_CALENDAR_ID = longPreferencesKey("selected_device_calendar_id")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            persistentNotificationEnabled = prefs[Keys.PERSISTENT_NOTIFICATION] ?: true,
            calendarSyncEnabled = prefs[Keys.CALENDAR_SYNC_ENABLED] ?: false,
            selectedDeviceCalendarId = prefs[Keys.SELECTED_CALENDAR_ID]
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.id }
    }

    suspend fun setPersistentNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PERSISTENT_NOTIFICATION] = enabled }
    }

    suspend fun setCalendarSyncConfig(enabled: Boolean, calendarId: Long?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CALENDAR_SYNC_ENABLED] = enabled
            if (calendarId != null) {
                prefs[Keys.SELECTED_CALENDAR_ID] = calendarId
            } else {
                prefs.remove(Keys.SELECTED_CALENDAR_ID)
            }
        }
    }
}
