package com.nura.calendar.data.reminder

import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.data.db.ReminderDao
import com.nura.calendar.data.db.ReminderEntity
import com.nura.calendar.sync.DeviceCalendarSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val alarmScheduler: ReminderAlarmScheduler,
    private val syncManagerProvider: () -> DeviceCalendarSyncManager? = { null },
    private val onRemindersChanged: (suspend () -> Unit)? = null
) {

    private val backgroundSyncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

    suspend fun getAllRemindersSnapshot(): List<Reminder> =
        reminderDao.getAllReminders().map { it.toDomain() }

    suspend fun getReminderById(id: Long): Reminder? =
        reminderDao.getReminderById(id)?.toDomain()

    suspend fun saveReminder(reminder: Reminder): Long {
        val now = System.currentTimeMillis()
        val savedId = if (reminder.id == 0L) {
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
        triggerPostMutationWork()
        return savedId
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
        triggerPostMutationWork()
    }

    suspend fun deleteReminder(id: Long) {
        alarmScheduler.cancelForReminder(id)
        syncManagerProvider()?.onLocalReminderDeleted(id)
        reminderDao.deleteReminderById(id)
        triggerPostMutationWork()
    }

    suspend fun importNonDuplicateReminders(candidates: List<Reminder>): Int {
        val existingKeys = reminderDao.getAllReminders()
            .map { com.nura.calendar.data.backup.BackupSerializer.reminderDedupKey(it.toDomain()) }
            .toMutableSet()
        val now = System.currentTimeMillis()
        var importedCount = 0
        for (candidate in candidates) {
            if (candidate.title.isBlank()) continue
            val key = com.nura.calendar.data.backup.BackupSerializer.reminderDedupKey(candidate)
            if (existingKeys.add(key)) {
                val newId = reminderDao.insertReminder(
                    ReminderEntity.fromDomain(
                        candidate.copy(
                            id = 0L,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                )
                alarmScheduler.scheduleNextForReminder(candidate.copy(id = newId), now)
                importedCount++
            }
        }
        if (importedCount > 0) {
            triggerPostMutationWork()
        }
        return importedCount
    }

    suspend fun rescheduleAllActiveReminders() {
        val all = reminderDao.getAllReminders().map { it.toDomain() }
        alarmScheduler.rescheduleAll(all)
    }

    private fun triggerPostMutationWork() {
        backgroundSyncScope.launch {
            onRemindersChanged?.invoke()
            syncManagerProvider()?.syncIfEnabled()
        }
    }
}
