package com.nura.calendar.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ReminderEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NuraDatabase : RoomDatabase() {

    abstract fun reminderDao(): ReminderDao

    companion object {
        private const val DB_NAME = "nura_calendar.db"

        @Volatile
        private var INSTANCE: NuraDatabase? = null

        fun getInstance(context: Context): NuraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NuraDatabase::class.java,
                    DB_NAME
                )
                    // Never call fallbackToDestructiveMigration: user data must always be preserved via migrations.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
