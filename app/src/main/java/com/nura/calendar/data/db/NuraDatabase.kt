package com.nura.calendar.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ReminderEntity::class,
        CalendarSyncLinkEntity::class,
        CalendarSyncTombstoneEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class NuraDatabase : RoomDatabase() {

    abstract fun reminderDao(): ReminderDao
    abstract fun calendarSyncDao(): CalendarSyncDao

    companion object {
        private const val DB_NAME = "nura_calendar.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_sync_links` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `reminderId` INTEGER NOT NULL,
                        `calendarId` INTEGER NOT NULL,
                        `providerEventId` INTEGER NOT NULL,
                        `windowIndex` INTEGER NOT NULL,
                        `occurrenceEpochDay` INTEGER NOT NULL,
                        `lastSyncedTitle` TEXT NOT NULL,
                        `lastSyncedStartMillis` INTEGER NOT NULL,
                        `lastSyncedDescription` TEXT NOT NULL,
                        `lastSyncedLocation` TEXT NOT NULL,
                        `lastSyncedAtMillis` INTEGER NOT NULL,
                        `originatedFromProvider` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_calendar_sync_links_reminderId` ON `calendar_sync_links` (`reminderId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_calendar_sync_links_calendarId_providerEventId` ON `calendar_sync_links` (`calendarId`, `providerEventId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_sync_tombstones` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `calendarId` INTEGER NOT NULL,
                        `providerEventId` INTEGER NOT NULL,
                        `deletedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_calendar_sync_tombstones_calendarId_providerEventId` ON `calendar_sync_tombstones` (`calendarId`, `providerEventId`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: NuraDatabase? = null

        fun getInstance(context: Context): NuraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NuraDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    // Never call fallbackToDestructiveMigration: user data must always be preserved.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
