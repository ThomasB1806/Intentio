package com.tom.intentio.data

import androidx.room.withTransaction
import com.tom.intentio.data.local.ActivityRecord
import com.tom.intentio.data.local.CategoryRecord
import com.tom.intentio.data.local.DailyOutcomeRecord
import com.tom.intentio.data.local.IntentioDatabase
import com.tom.intentio.data.local.WeeklyGoalRecord
import com.tom.intentio.domain.Category
import com.tom.intentio.domain.DEFAULT_CATEGORY_ICON_KEY
import com.tom.intentio.domain.DailyOutcome
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class TrackingExportSnapshot(
    val categories: List<Category>,
    val activities: List<TrackedActivity>,
    val goals: List<WeeklyGoal>,
    val outcomes: List<ExportedDailyOutcome>
)

data class ExportedDailyOutcome(
    val id: String,
    val activityId: String,
    val date: LocalDate,
    val value: Boolean
)

interface TrackingRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeActivities(): Flow<List<TrackedActivity>>
    fun observeGoals(): Flow<List<WeeklyGoal>>
    fun observeOutcomesForDate(date: LocalDate): Flow<List<DailyOutcome>>
    fun observeOutcomesBetween(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyOutcome>>
    suspend fun exportSnapshot(): TrackingExportSnapshot
    suspend fun createCategory(
        name: String,
        iconKey: String = DEFAULT_CATEGORY_ICON_KEY
    ): String
    suspend fun updateCategory(
        id: String,
        name: String,
        iconKey: String = DEFAULT_CATEGORY_ICON_KEY
    )
    suspend fun deleteCategory(id: String): Boolean
    suspend fun createActivity(name: String, categoryId: String): String
    suspend fun updateActivity(id: String, name: String, categoryId: String)
    suspend fun setGoal(activityId: String, goal: WeeklyGoal?)
    suspend fun recordOutcome(activityId: String, date: LocalDate)
    suspend fun clearOutcome(activityId: String, date: LocalDate)
}

class RoomTrackingRepository(
    private val database: IntentioDatabase
) : TrackingRepository {
    private val categoryDao = database.categoryDao()
    private val activityDao = database.activityDao()
    private val weeklyGoalDao = database.weeklyGoalDao()
    private val dailyOutcomeDao = database.dailyOutcomeDao()

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { records ->
            records.map { Category(it.id, it.name, it.iconKey) }
        }

    override fun observeActivities(): Flow<List<TrackedActivity>> =
        activityDao.observeAll().map { records ->
            records.map { TrackedActivity(it.id, it.categoryId, it.name, it.createdDate) }
        }

    override fun observeGoals(): Flow<List<WeeklyGoal>> =
        weeklyGoalDao.observeAll().map { records ->
            records.map { WeeklyGoal(it.activityId, it.mode, it.targetDays) }
        }

    override fun observeOutcomesForDate(date: LocalDate): Flow<List<DailyOutcome>> =
        dailyOutcomeDao.observeForDate(date).map { records ->
            records.map { DailyOutcome(it.id, it.activityId, it.date) }
        }

    override fun observeOutcomesBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyOutcome>> =
        dailyOutcomeDao.observeBetween(startDate, endDate).map { records ->
            records.map { DailyOutcome(it.id, it.activityId, it.date) }
        }

        override suspend fun exportSnapshot(): TrackingExportSnapshot = database.withTransaction {
            TrackingExportSnapshot(
                categories = categoryDao.getAllForExport().map {
                    Category(it.id, it.name, it.iconKey)
                },
                activities = activityDao.getAllForExport().map {
                    TrackedActivity(it.id, it.categoryId, it.name, it.createdDate)
                },
                goals = weeklyGoalDao.getAllForExport().map {
                    WeeklyGoal(it.activityId, it.mode, it.targetDays)
                },
                outcomes = dailyOutcomeDao.getAllForExport().map {
                    ExportedDailyOutcome(it.id, it.activityId, it.date, it.value)
                }
            )
        }

    override suspend fun createCategory(name: String, iconKey: String): String {
        val id = UUID.randomUUID().toString()
        categoryDao.insert(CategoryRecord(id, name, iconKey))
        return id
    }

    override suspend fun updateCategory(id: String, name: String, iconKey: String) {
        categoryDao.update(CategoryRecord(id, name, iconKey))
    }

    override suspend fun deleteCategory(id: String): Boolean = database.withTransaction {
        if (activityDao.countByCategory(id) > 0) {
            false
        } else {
            categoryDao.deleteById(id) > 0
        }
    }

    override suspend fun createActivity(name: String, categoryId: String): String {
        val id = UUID.randomUUID().toString()
        activityDao.insert(ActivityRecord(id, categoryId, name, LocalDate.now()))
        return id
    }

    override suspend fun updateActivity(id: String, name: String, categoryId: String) {
        activityDao.updateDetails(id, name, categoryId)
    }

    override suspend fun setGoal(activityId: String, goal: WeeklyGoal?) {
        if (goal == null) {
            weeklyGoalDao.deleteByActivity(activityId)
            return
        }
        require(goal.activityId == activityId)
        require(goal.targetDays >= 0)
        weeklyGoalDao.upsert(WeeklyGoalRecord(activityId, goal.mode, goal.targetDays))
    }

    override suspend fun recordOutcome(activityId: String, date: LocalDate) {
        database.withTransaction {
            val existing = dailyOutcomeDao.getByActivityAndDate(activityId, date)
            if (existing == null) {
                dailyOutcomeDao.insert(
                    DailyOutcomeRecord(UUID.randomUUID().toString(), activityId, date, true)
                )
            } else {
                dailyOutcomeDao.updateValue(activityId, date, true)
            }
        }
    }

    override suspend fun clearOutcome(activityId: String, date: LocalDate) {
        dailyOutcomeDao.deleteByActivityAndDate(activityId, date)
    }
}