package com.nura.calendar.sync

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.nura.calendar.alarms.ReminderAlarmScheduler
import com.nura.calendar.core.calendar.ShamsiDate
import com.nura.calendar.data.db.CalendarSyncDao
import com.nura.calendar.data.db.CalendarSyncLinkEntity
import com.nura.calendar.data.db.CalendarSyncTombstoneEntity
import com.nura.calendar.data.db.ReminderDao
import com.nura.calendar.data.db.ReminderEntity
import com.nura.calendar.data.reminder.AlertOffset
import com.nura.calendar.data.reminder.Reminder
import com.nura.calendar.data.reminder.ReminderColor
import com.nura.calendar.data.reminder.ReminderRepeat
import com.nura.calendar.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.util.TimeZone

data class DeviceCalendarInfo(
    val id: Long,
    val displayName: String,
    val accountName: String,
    val colorInt: Int
)

data class SyncResultSummary(
    val pushedToProvider: Int = 0,
    val importedFromProvider: Int = 0,
    val updatedFromProvider: Int = 0,
    val deletedCount: Int = 0,
    val skippedReason: String? = null
)

private data class ProviderEventRow(
    val eventId: Long,
    val title: String,
    val description: String,
    val location: String,
    val dtStartMillis: Long,
    val rrule: String?,
    val deleted: Boolean
)

class DeviceCalendarSyncManager(
    private val context: Context,
    private val reminderDao: ReminderDao,
    private val syncDao: CalendarSyncDao,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: ReminderAlarmScheduler
) {

    private val syncMutex = Mutex()

    fun hasCalendarPermissions(): Boolean {
        val readGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        val writeGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        return readGranted && writeGranted
    }

    suspend fun listWritableCalendars(): List<DeviceCalendarInfo> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return@withContext emptyList()
        }

        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL
        )
        val selection = "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val selectionArgs = arrayOf(
            CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()
        )

        val results = mutableListOf<DeviceCalendarInfo>()
        try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val accIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_NAME)
                val colorIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_COLOR)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val displayName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() } ?: "Calendar #$id"
                    val accountName = cursor.getString(accIdx).orEmpty()
                    val color = if (cursor.isNull(colorIdx)) 0xFF1E88E5.toInt() else cursor.getInt(colorIdx)
                    results.add(
                        DeviceCalendarInfo(
                            id = id,
                            displayName = displayName,
                            accountName = accountName,
                            colorInt = color
                        )
                    )
                }
            }
        } catch (_: SecurityException) {
            return@withContext emptyList()
        }
        results
    }

    /**
     * Records deletion tombstones when a synced reminder is deleted in Nura, and removes the
     * corresponding CalendarContract events immediately if permission is currently granted.
     */
    suspend fun onLocalReminderDeleted(reminderId: Long) = withContext(Dispatchers.IO) {
        val links = syncDao.getLinksForReminder(reminderId)
        if (links.isEmpty()) return@withContext

        val now = System.currentTimeMillis()
        val canWrite = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED

        for (link in links) {
            if (canWrite && deleteProviderEvent(link.providerEventId)) {
                syncDao.deleteLinkById(link.id)
            } else {
                syncDao.insertTombstone(
                    CalendarSyncTombstoneEntity(
                        calendarId = link.calendarId,
                        providerEventId = link.providerEventId,
                        deletedAtMillis = now
                    )
                )
                syncDao.deleteLinkById(link.id)
            }
        }
    }

    /**
     * Performs a full two-way synchronization pass between Nura's Room database and the user's
     * chosen device calendar via Android's CalendarContract.
     */
    suspend fun syncIfEnabled(): SyncResultSummary = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val settings = settingsRepository.settingsFlow.first()
            val calendarId = settings.selectedDeviceCalendarId
            if (!settings.calendarSyncEnabled || calendarId == null) {
                return@withLock SyncResultSummary(skippedReason = "sync_disabled")
            }
            if (!hasCalendarPermissions()) {
                return@withLock SyncResultSummary(skippedReason = "permission_denied")
            }

            performTwoWaySyncLocked(calendarId)
        }
    }

    private suspend fun performTwoWaySyncLocked(calendarId: Long): SyncResultSummary {
        var pushed = 0
        var imported = 0
        var updatedFromProvider = 0
        var deleted = 0

        val now = System.currentTimeMillis()
        val zoneId = ZoneId.systemDefault()
        val todayShamsi = ShamsiDate.today(zoneId)

        // Step 1: Flush pending deletion tombstones to CalendarContract
        val tombstones = syncDao.getTombstonesForCalendar(calendarId)
        for (tomb in tombstones) {
            if (deleteProviderEvent(tomb.providerEventId)) {
                syncDao.deleteTombstoneById(tomb.id)
                deleted++
            }
        }

        // Step 2: Query current events in the selected device calendar
        val providerEventsById = queryProviderEvents(calendarId)
        val existingLinks = syncDao.getLinksForCalendar(calendarId)
        val linksByReminderId = existingLinks.groupBy { it.reminderId }.toMutableMap()
        val linkedProviderIds = existingLinks.map { it.providerEventId }.toMutableSet()
        val remainingTombstoneIds = syncDao.getTombstonesForCalendar(calendarId)
            .map { it.providerEventId }
            .toSet()

        val localRemindersById = reminderDao.getAllReminders()
            .associate { it.id to it.toDomain() }
            .toMutableMap()

        // Step 3: Reconcile already-linked reminders (detect remote deletions & remote edits)
        for ((reminderId, links) in linksByReminderId.toMap()) {
            val localReminder = localRemindersById[reminderId]
            if (localReminder == null) {
                // Local reminder no longer exists -> delete any lingering provider events
                for (link in links) {
                    deleteProviderEvent(link.providerEventId)
                    syncDao.deleteLinkById(link.id)
                    linkedProviderIds.remove(link.providerEventId)
                    deleted++
                }
                linksByReminderId.remove(reminderId)
                continue
            }

            // Check if provider deleted the event(s)
            val activeProviderRows = links.mapNotNull { link ->
                val row = providerEventsById[link.providerEventId]
                if (row == null || row.deleted) null else (link to row)
            }

            if (activeProviderRows.isEmpty()) {
                // User deleted the event in Google/Device Calendar -> delete in Nura too
                alarmScheduler.cancelForReminder(reminderId)
                reminderDao.deleteReminderById(reminderId)
                syncDao.deleteLinksForReminder(reminderId)
                localRemindersById.remove(reminderId)
                linksByReminderId.remove(reminderId)
                links.forEach { linkedProviderIds.remove(it.providerEventId) }
                deleted++
                continue
            }

            // For single-event reminders (NONE / DAILY / WEEKLY), check if provider edited fields
            if (localReminder.repeat != ReminderRepeat.SHAMSI_MONTHLY &&
                localReminder.repeat != ReminderRepeat.SHAMSI_YEARLY
            ) {
                val (primaryLink, providerRow) = activeProviderRows.first()
                val providerChangedSinceLastSync =
                    providerRow.title != primaryLink.lastSyncedTitle ||
                        providerRow.dtStartMillis != primaryLink.lastSyncedStartMillis ||
                        providerRow.description != primaryLink.lastSyncedDescription ||
                        providerRow.location != primaryLink.lastSyncedLocation

                val localUnchangedSinceLastSync =
                    localReminder.updatedAtEpochMillis <= primaryLink.lastSyncedAtMillis + 500L

                if (providerChangedSinceLastSync && localUnchangedSinceLastSync) {
                    val newZdt = Instant.ofEpochMilli(providerRow.dtStartMillis).atZone(zoneId)
                    val newShamsi = ShamsiDate.fromLocalDate(newZdt.toLocalDate())
                    val updatedLocal = localReminder.copy(
                        title = providerRow.title.ifBlank { localReminder.title },
                        shamsiYear = newShamsi.year,
                        shamsiMonth = newShamsi.month,
                        shamsiDay = newShamsi.day,
                        hour = newZdt.hour,
                        minute = newZdt.minute,
                        description = providerRow.description,
                        location = providerRow.location,
                        // Note: category, link, and color remain intact in Room!
                        updatedAtEpochMillis = now
                    )
                    reminderDao.updateReminder(ReminderEntity.fromDomain(updatedLocal))
                    alarmScheduler.scheduleNextForReminder(updatedLocal, now)
                    localRemindersById[reminderId] = updatedLocal

                    // Ensure provider has no duplicate alert on this synced event
                    suppressProviderAlerts(providerRow.eventId)

                    val refreshedLink = primaryLink.copy(
                        occurrenceEpochDay = newShamsi.toEpochDay(),
                        lastSyncedTitle = updatedLocal.title,
                        lastSyncedStartMillis = providerRow.dtStartMillis,
                        lastSyncedDescription = updatedLocal.description,
                        lastSyncedLocation = updatedLocal.location,
                        lastSyncedAtMillis = now
                    )
                    syncDao.updateLink(refreshedLink)
                    linksByReminderId[reminderId] = listOf(refreshedLink)
                    updatedFromProvider++
                }
            }
        }

        // Step 4: Push local Nura reminders (new or locally modified or rolling-window advancement) to CalendarContract
        for ((reminderId, reminder) in localRemindersById) {
            if (reminder.isCompleted && reminder.repeat == ReminderRepeat.NONE) {
                // Remove completed one-off reminder from calendar provider if linked
                val oldLinks = linksByReminderId[reminderId].orEmpty()
                for (link in oldLinks) {
                    deleteProviderEvent(link.providerEventId)
                    syncDao.deleteLinkById(link.id)
                    linkedProviderIds.remove(link.providerEventId)
                }
                continue
            }

            val plannedSpecs = RollingWindowPlanner.planProviderEvents(
                reminder = reminder,
                referenceToday = todayShamsi,
                zoneId = zoneId
            )
            val currentLinks = linksByReminderId[reminderId].orEmpty()

            if (reminder.repeat == ReminderRepeat.SHAMSI_MONTHLY ||
                reminder.repeat == ReminderRepeat.SHAMSI_YEARLY
            ) {
                // Match rolling-window instances by occurrenceEpochDay so advancing months never duplicate
                val existingByOccDay = currentLinks.associateBy { it.occurrenceEpochDay }.toMutableMap()

                for (spec in plannedSpecs) {
                    val occDay = spec.occurrenceDate.toEpochDay()
                    val matchedLink = existingByOccDay.remove(occDay)
                    if (matchedLink != null && providerEventsById[matchedLink.providerEventId]?.deleted == false) {
                        val needsPush = matchedLink.lastSyncedTitle != spec.title ||
                            matchedLink.lastSyncedStartMillis != spec.startEpochMillis ||
                            matchedLink.lastSyncedDescription != spec.description ||
                            matchedLink.lastSyncedLocation != spec.location

                        if (needsPush) {
                            updateProviderEvent(matchedLink.providerEventId, spec)
                            pushed++
                        }
                        suppressProviderAlerts(matchedLink.providerEventId)
                        syncDao.updateLink(
                            matchedLink.copy(
                                windowIndex = spec.windowIndex,
                                lastSyncedTitle = spec.title,
                                lastSyncedStartMillis = spec.startEpochMillis,
                                lastSyncedDescription = spec.description,
                                lastSyncedLocation = spec.location,
                                lastSyncedAtMillis = now
                            )
                        )
                    } else {
                        if (matchedLink != null) {
                            syncDao.deleteLinkById(matchedLink.id)
                        }
                        val newEventId = insertProviderEvent(calendarId, spec)
                        if (newEventId != null) {
                            linkedProviderIds.add(newEventId)
                            syncDao.insertLink(
                                CalendarSyncLinkEntity(
                                    reminderId = reminderId,
                                    calendarId = calendarId,
                                    providerEventId = newEventId,
                                    windowIndex = spec.windowIndex,
                                    occurrenceEpochDay = occDay,
                                    lastSyncedTitle = spec.title,
                                    lastSyncedStartMillis = spec.startEpochMillis,
                                    lastSyncedDescription = spec.description,
                                    lastSyncedLocation = spec.location,
                                    lastSyncedAtMillis = now,
                                    originatedFromProvider = false
                                )
                            )
                            pushed++
                        }
                    }
                }

                // Remove outdated rolling-window links outside the new window or after anchor change
                for (obsolete in existingByOccDay.values) {
                    deleteProviderEvent(obsolete.providerEventId)
                    syncDao.deleteLinkById(obsolete.id)
                    linkedProviderIds.remove(obsolete.providerEventId)
                }
            } else {
                val spec = plannedSpecs.first()
                val primaryLink = currentLinks.firstOrNull()
                // Clean up any extra rolling-window links if user switched from Shamsi monthly to NONE/DAILY/WEEKLY
                for (extra in currentLinks.drop(1)) {
                    deleteProviderEvent(extra.providerEventId)
                    syncDao.deleteLinkById(extra.id)
                    linkedProviderIds.remove(extra.providerEventId)
                }

                if (primaryLink != null && providerEventsById[primaryLink.providerEventId]?.deleted == false) {
                    val needsPush = reminder.updatedAtEpochMillis > primaryLink.lastSyncedAtMillis ||
                        primaryLink.lastSyncedTitle != spec.title ||
                        primaryLink.lastSyncedStartMillis != spec.startEpochMillis ||
                        primaryLink.lastSyncedDescription != spec.description ||
                        primaryLink.lastSyncedLocation != spec.location

                    if (needsPush) {
                        updateProviderEvent(primaryLink.providerEventId, spec)
                        pushed++
                    }
                    suppressProviderAlerts(primaryLink.providerEventId)
                    syncDao.updateLink(
                        primaryLink.copy(
                            windowIndex = 0,
                            occurrenceEpochDay = spec.occurrenceDate.toEpochDay(),
                            lastSyncedTitle = spec.title,
                            lastSyncedStartMillis = spec.startEpochMillis,
                            lastSyncedDescription = spec.description,
                            lastSyncedLocation = spec.location,
                            lastSyncedAtMillis = now
                        )
                    )
                } else {
                    if (primaryLink != null) {
                        syncDao.deleteLinkById(primaryLink.id)
                    }
                    val newEventId = insertProviderEvent(calendarId, spec)
                    if (newEventId != null) {
                        linkedProviderIds.add(newEventId)
                        syncDao.insertLink(
                            CalendarSyncLinkEntity(
                                reminderId = reminderId,
                                calendarId = calendarId,
                                providerEventId = newEventId,
                                windowIndex = 0,
                                occurrenceEpochDay = spec.occurrenceDate.toEpochDay(),
                                lastSyncedTitle = spec.title,
                                lastSyncedStartMillis = spec.startEpochMillis,
                                lastSyncedDescription = spec.description,
                                lastSyncedLocation = spec.location,
                                lastSyncedAtMillis = now,
                                originatedFromProvider = false
                            )
                        )
                        pushed++
                    }
                }
            }
        }

        // Step 5: Import unlinked events created directly in the selected device calendar (two-way create!)
        val importHorizonStart = now - 90L * 24L * 3600L * 1_000L
        val importHorizonEnd = now + 3L * 365L * 24L * 3600L * 1_000L

        for ((eventId, row) in providerEventsById) {
            if (row.deleted) continue
            if (eventId in linkedProviderIds) continue
            if (eventId in remainingTombstoneIds) continue
            if (row.dtStartMillis < importHorizonStart && row.rrule.isNullOrBlank()) continue
            if (row.dtStartMillis > importHorizonEnd) continue

            val zdt = Instant.ofEpochMilli(row.dtStartMillis).atZone(zoneId)
            val shamsi = ShamsiDate.fromLocalDate(zdt.toLocalDate())
            val repeat = RollingWindowPlanner.parseProviderRrule(row.rrule)
            val importedTitle = row.title.ifBlank { "رویداد تقویم / Calendar Event" }

            val newReminder = Reminder(
                title = importedTitle,
                category = "",
                shamsiYear = shamsi.year,
                shamsiMonth = shamsi.month,
                shamsiDay = shamsi.day,
                hour = zdt.hour,
                minute = zdt.minute,
                alertOffset = AlertOffset.AT_TIME,
                repeat = repeat,
                description = row.description,
                location = row.location,
                link = "",
                color = ReminderColor.BLUE,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )

            val newReminderId = reminderDao.insertReminder(ReminderEntity.fromDomain(newReminder))
            val saved = newReminder.copy(id = newReminderId)
            alarmScheduler.scheduleNextForReminder(saved, now)

            // Suppress provider's own reminder alert so the user does not receive two alerts
            suppressProviderAlerts(eventId)

            syncDao.insertLink(
                CalendarSyncLinkEntity(
                    reminderId = newReminderId,
                    calendarId = calendarId,
                    providerEventId = eventId,
                    windowIndex = 0,
                    occurrenceEpochDay = shamsi.toEpochDay(),
                    lastSyncedTitle = saved.title,
                    lastSyncedStartMillis = row.dtStartMillis,
                    lastSyncedDescription = saved.description,
                    lastSyncedLocation = saved.location,
                    lastSyncedAtMillis = now,
                    originatedFromProvider = true
                )
            )
            linkedProviderIds.add(eventId)
            imported++
        }

        return SyncResultSummary(
            pushedToProvider = pushed,
            importedFromProvider = imported,
            updatedFromProvider = updatedFromProvider,
            deletedCount = deleted
        )
    }

    private fun queryProviderEvents(calendarId: Long): Map<Long, ProviderEventRow> {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyMap()
        }

        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DESCRIPTION,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.RRULE,
            CalendarContract.Events.DELETED
        )
        val selection = "${CalendarContract.Events.CALENDAR_ID} = ?"
        val selectionArgs = arrayOf(calendarId.toString())

        val map = HashMap<Long, ProviderEventRow>()
        try {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events._ID)
                val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.TITLE)
                val descIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.DESCRIPTION)
                val locIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.EVENT_LOCATION)
                val startIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.DTSTART)
                val rruleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.RRULE)
                val delIdx = cursor.getColumnIndexOrThrow(CalendarContract.Events.DELETED)

                while (cursor.moveToNext()) {
                    if (cursor.isNull(startIdx)) continue
                    val id = cursor.getLong(idIdx)
                    map[id] = ProviderEventRow(
                        eventId = id,
                        title = cursor.getString(titleIdx).orEmpty(),
                        description = cursor.getString(descIdx).orEmpty(),
                        location = cursor.getString(locIdx).orEmpty(),
                        dtStartMillis = cursor.getLong(startIdx),
                        rrule = cursor.getString(rruleIdx),
                        deleted = !cursor.isNull(delIdx) && cursor.getInt(delIdx) != 0
                    )
                }
            }
        } catch (_: SecurityException) {
            return emptyMap()
        }
        return map
    }

    private fun insertProviderEvent(calendarId: Long, spec: PlannedProviderEvent): Long? {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return null
        }

        val values = buildEventContentValues(calendarId, spec)
        return try {
            val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
            val eventId = uri?.let { ContentUris.parseId(it) }?.takeIf { it > 0L }
            if (eventId != null) {
                suppressProviderAlerts(eventId)
            }
            eventId
        } catch (_: Exception) {
            null
        }
    }

    private fun updateProviderEvent(eventId: Long, spec: PlannedProviderEvent): Boolean {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val values = buildEventContentValues(calendarId = null, spec = spec)
        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
        return try {
            val rows = context.contentResolver.update(uri, values, null, null)
            suppressProviderAlerts(eventId)
            rows >= 0
        } catch (_: Exception) {
            false
        }
    }

    private fun deleteProviderEvent(eventId: Long): Boolean {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
        return try {
            context.contentResolver.delete(uri, null, null)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Prevents a duplicate second notification from the device calendar app by clearing
     * CalendarContract.Reminders rows and setting HAS_ALARM = 0 on Nura-managed events.
     */
    private fun suppressProviderAlerts(eventId: Long) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            context.contentResolver.delete(
                CalendarContract.Reminders.CONTENT_URI,
                "${CalendarContract.Reminders.EVENT_ID} = ?",
                arrayOf(eventId.toString())
            )
            val noAlarmValues = ContentValues().apply {
                put(CalendarContract.Events.HAS_ALARM, 0)
            }
            val eventUri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
            context.contentResolver.update(eventUri, noAlarmValues, null, null)
        } catch (_: Exception) {
            // Best-effort cleanup
        }
    }

    private fun buildEventContentValues(
        calendarId: Long?,
        spec: PlannedProviderEvent
    ): ContentValues {
        return ContentValues().apply {
            if (calendarId != null) {
                put(CalendarContract.Events.CALENDAR_ID, calendarId)
            }
            put(CalendarContract.Events.TITLE, spec.title)
            put(CalendarContract.Events.DESCRIPTION, spec.description)
            put(CalendarContract.Events.EVENT_LOCATION, spec.location)
            put(CalendarContract.Events.DTSTART, spec.startEpochMillis)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            // Avoid a second alert from the device calendar app
            put(CalendarContract.Events.HAS_ALARM, 0)

            if (spec.rrule != null) {
                put(CalendarContract.Events.RRULE, spec.rrule)
                put(CalendarContract.Events.DURATION, spec.duration ?: "PT30M")
                putNull(CalendarContract.Events.DTEND)
            } else {
                put(CalendarContract.Events.DTEND, spec.endEpochMillis ?: (spec.startEpochMillis + 1_800_000L))
                putNull(CalendarContract.Events.RRULE)
                putNull(CalendarContract.Events.DURATION)
            }
        }
    }
}
