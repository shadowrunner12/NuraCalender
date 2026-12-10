package com.nura.calendar.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders ORDER BY anchorEpochDay ASC, hour ASC, minute ASC, id ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY anchorEpochDay ASC, hour ASC, minute ASC, id ASC")
    suspend fun getAllReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Query(
        """
        SELECT * FROM reminders
        WHERE title LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
           OR location LIKE '%' || :query || '%'
           OR link LIKE '%' || :query || '%'
        ORDER BY anchorEpochDay ASC, hour ASC, minute ASC, id ASC
        """
    )
    fun searchReminders(query: String): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(entity: ReminderEntity): Long

    @Update
    suspend fun updateReminder(entity: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)
}
