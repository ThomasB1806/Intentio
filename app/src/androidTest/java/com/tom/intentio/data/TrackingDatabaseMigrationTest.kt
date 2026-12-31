package com.tom.intentio.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.local.IntentioDatabase
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackingDatabaseMigrationTest {
    @Test
    fun migrationBackfillsActivityDatesAndPreservesOutcomes() {
        val databaseName = "tracking-migration-test"
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(databaseName)
        val migrationDateBefore = LocalDate.now()

        context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { database ->
            database.execSQL(
                "CREATE TABLE categories (id TEXT NOT NULL, name TEXT NOT NULL, PRIMARY KEY(id))"
            )
            database.execSQL(
                """CREATE TABLE activities (
                    id TEXT NOT NULL,
                    categoryId TEXT NOT NULL,
                    name TEXT NOT NULL,
                    PRIMARY KEY(id),
                    FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE RESTRICT
                )""".trimIndent()
            )
            database.execSQL(
                """CREATE TABLE weekly_goals (
                    activityId TEXT NOT NULL,
                    mode TEXT NOT NULL,
                    targetDays INTEGER NOT NULL,
                    PRIMARY KEY(activityId),
                    FOREIGN KEY(activityId) REFERENCES activities(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )""".trimIndent()
            )
            database.execSQL(
                """CREATE TABLE daily_outcomes (
                    id TEXT NOT NULL,
                    activityId TEXT NOT NULL,
                    date TEXT NOT NULL,
                    value INTEGER NOT NULL,
                    PRIMARY KEY(id),
                    FOREIGN KEY(activityId) REFERENCES activities(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )""".trimIndent()
            )
            database.execSQL("CREATE INDEX index_activities_categoryId ON activities(categoryId)")
            database.execSQL("CREATE INDEX index_daily_outcomes_activityId ON daily_outcomes(activityId)")
            database.execSQL(
                "CREATE UNIQUE INDEX index_daily_outcomes_activityId_date ON daily_outcomes(activityId, date)"
            )
            database.execSQL(
                "CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)"
            )
            database.execSQL(
                "INSERT INTO room_master_table (id, identity_hash) VALUES (42, '4a442a776480e6830a3484114895bddd')"
            )
            database.execSQL("INSERT INTO categories(id, name) VALUES ('category', 'Sport')")
            database.execSQL("INSERT INTO activities(id, categoryId, name) VALUES ('with-outcomes', 'category', 'Hiking')")
            database.execSQL("INSERT INTO activities(id, categoryId, name) VALUES ('without-outcomes', 'category', 'Climbing')")
            database.execSQL(
                "INSERT INTO daily_outcomes(id, activityId, date, value) VALUES ('older-no', 'with-outcomes', '2026-01-02', 0)"
            )
            database.execSQL(
                "INSERT INTO daily_outcomes(id, activityId, date, value) VALUES ('newer-yes', 'with-outcomes', '2026-01-05', 1)"
            )
            database.execSQL(
                "INSERT INTO weekly_goals(activityId, mode, targetDays) VALUES ('with-outcomes', 'MINIMUM', 2)"
            )
            database.version = 1
        }

        val roomDatabase = Room.databaseBuilder(context, IntentioDatabase::class.java, databaseName)
            .addMigrations(IntentioDatabase.MIGRATION_1_2, IntentioDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        val migrationDateAfter = LocalDate.now()
        try {
            val database = roomDatabase.openHelper.writableDatabase
            val categories = database.query("SELECT id, name, iconKey FROM categories")
            try {
                assertTrue(categories.moveToNext())
                assertEquals("category", categories.getString(0))
                assertEquals("Sport", categories.getString(1))
                assertEquals("folder", categories.getString(2))
                assertTrue(!categories.moveToNext())
            } finally {
                categories.close()
            }

            val activities = database.query("SELECT id, createdDate FROM activities ORDER BY id")
            try {
            assertTrue(activities.moveToNext())
            assertEquals("with-outcomes", activities.getString(0))
            assertEquals("2026-01-02", activities.getString(1))

            assertTrue(activities.moveToNext())
            assertEquals("without-outcomes", activities.getString(0))
            val noOutcomeDate = LocalDate.parse(activities.getString(1))
            assertTrue(!noOutcomeDate.isBefore(migrationDateBefore))
            assertTrue(!noOutcomeDate.isAfter(migrationDateAfter))
            assertTrue(!activities.moveToNext())
            } finally {
                activities.close()
            }

            val outcomes = database.query("SELECT id, value FROM daily_outcomes ORDER BY id")
            try {
            assertTrue(outcomes.moveToNext())
            assertEquals("newer-yes", outcomes.getString(0))
            assertEquals(1, outcomes.getInt(1))
            assertTrue(outcomes.moveToNext())
            assertEquals("older-no", outcomes.getString(0))
            assertEquals(0, outcomes.getInt(1))
            assertTrue(!outcomes.moveToNext())
            } finally {
                outcomes.close()
            }

            val goals = database.query("SELECT activityId, mode, targetDays FROM weekly_goals")
            try {
                assertTrue(goals.moveToNext())
                assertEquals("with-outcomes", goals.getString(0))
                assertEquals("MINIMUM", goals.getString(1))
                assertEquals(2, goals.getInt(2))
                assertTrue(!goals.moveToNext())
            } finally {
                goals.close()
            }
        } finally {
            roomDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }
}