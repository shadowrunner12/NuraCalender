package com.nura.calendar.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface CalendarSyncDao {

    @Query("SELECT * FROM calendar_sync_links WHERE calendarId = :calendarId ORDER BY reminderId ASC, windowIndex ASC")
    suspend fun getLinksForCalendar(calendarId: Long): List<CalendarSyncLinkEntity>

    @Query("SELECT * FROM calendar_sync_links WHERE reminderId = :reminderId ORDER BY windowIndex ASC")
    suspend fun getLinksForReminder(reminderId: Long): List<CalendarSyncLinkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: CalendarSyncLinkEntity): Long

    @Update
    suspend fun updateLink(link: CalendarSyncLinkEntity)

    @Query("DELETE FROM calendar_sync_links WHERE id = :id")
    suspend fun deleteLinkById(id: Long)

    @Query("DELETE FROM calendar_sync_links WHERE reminderId = :reminderId")
    suspend fun deleteLinksForReminder(reminderId: Long)

    @Query("SELECT * FROM calendar_sync_tombstones WHERE calendarId = :calendarId")
    suspend fun getTombstonesForCalendar(calendarId: Long): List<CalendarSyncTombstoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTombstone(tombstone: CalendarSyncTombstoneEntity): Long

    @Query("DELETE FROM calendar_sync_tombstones WHERE id = :id")
    suspend fun deleteTombstoneById(id: Long)
}
