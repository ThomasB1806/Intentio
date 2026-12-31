package com.tom.intentio.domain

import java.time.LocalDate

const val DEFAULT_CATEGORY_ICON_KEY = "folder"

enum class GoalMode {
    MINIMUM,
    MAXIMUM
}

data class Category(
    val id: String,
    val name: String,
    val iconKey: String
)

data class TrackedActivity(
    val id: String,
    val categoryId: String,
    val name: String,
    val createdDate: LocalDate
)

data class WeeklyGoal(
    val activityId: String,
    val mode: GoalMode,
    val targetDays: Int
)

data class DailyOutcome(
    val id: String,
    val activityId: String,
    val date: LocalDate
)