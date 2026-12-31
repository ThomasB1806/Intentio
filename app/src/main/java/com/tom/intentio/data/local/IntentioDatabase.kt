package com.tom.intentio.data.local

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

@Database(
    entities = [
        CategoryRecord::class,
        ActivityRecord::class,
        WeeklyGoalRecord::class,
        DailyOutcomeRecord::class
    ],
    version = 3,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE activities ADD COLUMN createdDate TEXT NOT NULL DEFAULT '1970-01-01'"
                )
                database.execSQL(
                    """
                    UPDATE activities
                    SET createdDate = COALESCE(
                        (SELECT MIN(date) FROM daily_outcomes WHERE daily_outcomes.activityId = activities.id),
                        ?
                    )
                    """.trimIndent(),
                    arrayOf(LocalDate.now().toString())
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE categories ADD COLUMN iconKey TEXT NOT NULL DEFAULT 'folder'"
                )
            }
        }
    }
}