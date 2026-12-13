package com.nura.calendar.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "calendar_sync_links",
    indices = [
        Index(value = ["reminderId"]),
        Index(value = ["calendarId", "providerEventId"], unique = true)
    ]
)
data class CalendarSyncLinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val reminderId: Long,
    val calendarId: Long,
    val providerEventId: Long,
    val windowIndex: Int,
    val occurrenceEpochDay: Long,
    val lastSyncedTitle: String,
    val lastSyncedStartMillis: Long,
    val lastSyncedDescription: String,
    val lastSyncedLocation: String,
    val lastSyncedAtMillis: Long,
    val originatedFromProvider: Boolean
)

@Entity(
    tableName = "calendar_sync_tombstones",
    indices = [
        Index(value = ["calendarId", "providerEventId"], unique = true)
    ]
)
data class CalendarSyncTombstoneEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val calendarId: Long,
    val providerEventId: Long,
    val deletedAtMillis: Long
)
