package com.tom.intentio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<CategoryRecord>>

    @Query("SELECT * FROM categories ORDER BY id")
    suspend fun getAllForExport(): List<CategoryRecord>

    @Insert
    suspend fun insert(category: CategoryRecord)

    @Update
    suspend fun update(category: CategoryRecord)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: String): Int
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<ActivityRecord>>

    @Query("SELECT * FROM activities ORDER BY id")
    suspend fun getAllForExport(): List<ActivityRecord>

    @Query("SELECT COUNT(*) FROM activities WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: String): Int

    @Insert
    suspend fun insert(activity: ActivityRecord)

    @Query("UPDATE activities SET name = :name, categoryId = :categoryId WHERE id = :id")
    suspend fun updateDetails(id: String, name: String, categoryId: String)
}

@Dao
interface WeeklyGoalDao {
    @Query("SELECT * FROM weekly_goals")
    fun observeAll(): Flow<List<WeeklyGoalRecord>>

    @Query("SELECT * FROM weekly_goals ORDER BY activityId")
    suspend fun getAllForExport(): List<WeeklyGoalRecord>

    @Query("SELECT * FROM weekly_goals WHERE activityId = :activityId")
    suspend fun getByActivity(activityId: String): WeeklyGoalRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: WeeklyGoalRecord)

    @Query("DELETE FROM weekly_goals WHERE activityId = :activityId")
    suspend fun deleteByActivity(activityId: String)
}

@Dao
interface DailyOutcomeDao {
    @Query("SELECT * FROM daily_outcomes WHERE date = :date AND value = 1 ORDER BY activityId")
    fun observeForDate(date: LocalDate): Flow<List<DailyOutcomeRecord>>

    @Query("SELECT * FROM daily_outcomes WHERE date BETWEEN :startDate AND :endDate AND value = 1 ORDER BY date, activityId")
    fun observeBetween(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyOutcomeRecord>>

    @Query("SELECT * FROM daily_outcomes ORDER BY date, id")
    suspend fun getAllForExport(): List<DailyOutcomeRecord>

    @Query("SELECT * FROM daily_outcomes WHERE activityId = :activityId AND date = :date")
    suspend fun getByActivityAndDate(activityId: String, date: LocalDate): DailyOutcomeRecord?

    @Insert
    suspend fun insert(outcome: DailyOutcomeRecord)

    @Query("DELETE FROM daily_outcomes WHERE activityId = :activityId AND date = :date")
    suspend fun deleteByActivityAndDate(activityId: String, date: LocalDate)

    @Query("UPDATE daily_outcomes SET value = :value WHERE activityId = :activityId AND date = :date")
    suspend fun updateValue(activityId: String, date: LocalDate, value: Boolean)
}