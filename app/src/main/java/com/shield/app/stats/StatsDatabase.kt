package com.shield.app.stats

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BlockedAttempt::class], version = 1, exportSchema = false)
abstract class StatsDatabase : RoomDatabase() {
    abstract fun blockedAttemptDao(): BlockedAttemptDao

    companion object {
        @Volatile private var INSTANCE: StatsDatabase? = null
        fun get(context: Context): StatsDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StatsDatabase::class.java,
                    "shield_stats.db"
                ).build().also { INSTANCE = it }
            }
    }
}
