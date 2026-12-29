package com.tom.intentio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CategoryRecord::class,
        ActivityRecord::class,
        WeeklyGoalRecord::class,
        DailyOutcomeRecord::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(TrackingConverters::class)
abstract class IntentioDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun activityDao(): ActivityDao
    abstract fun weeklyGoalDao(): WeeklyGoalDao
    abstract fun dailyOutcomeDao(): DailyOutcomeDao

    companion object {
        const val DATABASE_NAME = "intentio.db"
    }
}