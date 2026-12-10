package com.nura.calendar.data.reminder

import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.data.db.ReminderDao
import com.nura.calendar.data.db.ReminderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val alarmScheduler: ReminderAlarmScheduler
) {

    fun observeAllReminders(): Flow<List<Reminder>> =
        reminderDao.observeAllReminders().map { list -> list.map { it.toDomain() } }

    fun searchReminders(query: String): Flow<List<Reminder>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            observeAllReminders()
        } else {
            reminderDao.searchReminders(trimmed).map { list -> list.map { it.toDomain() } }
        }
    }

    suspend fun getReminderById(id: Long): Reminder? =
        reminderDao.getReminderById(id)?.toDomain()

    suspend fun saveReminder(reminder: Reminder): Long {
        val now = System.currentTimeMillis()
        return if (reminder.id == 0L) {
            val toInsert = reminder.copy(
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
            val newId = reminderDao.insertReminder(ReminderEntity.fromDomain(toInsert))
            val saved = toInsert.copy(id = newId)
            alarmScheduler.scheduleNextForReminder(saved, now)
            newId
        } else {
            val toUpdate = reminder.copy(
                snoozedUntilEpochMillis = null,
                updatedAtEpochMillis = now
            )
            reminderDao.updateReminder(ReminderEntity.fromDomain(toUpdate))
            alarmScheduler.scheduleNextForReminder(toUpdate, now)
            toUpdate.id
        }
    }

    suspend fun toggleCompleted(reminder: Reminder, completed: Boolean) {
        val now = System.currentTimeMillis()
        val updated = reminder.copy(
            isCompleted = completed,
            snoozedUntilEpochMillis = null,
            updatedAtEpochMillis = now
        )
        reminderDao.updateReminder(ReminderEntity.fromDomain(updated))
        alarmScheduler.scheduleNextForReminder(updated, now)
    }

    suspend fun deleteReminder(id: Long) {
        alarmScheduler.cancelForReminder(id)
        reminderDao.deleteReminderById(id)
    }

    suspend fun rescheduleAllActiveReminders() {
        val all = reminderDao.getAllReminders().map { it.toDomain() }
        alarmScheduler.rescheduleAll(all)
    }
}
