package com.tom.intentio.domain

data class WeeklyProgress(
    val yesDays: Int,
    val goalMode: GoalMode?,
    val targetDays: Int?,
    val isGoalMet: Boolean?
)

object WeeklyProgressCalculator {
    fun calculate(
        activityId: String,
        week: WeekRange,
        outcomes: Iterable<DailyOutcome>,
        goal: WeeklyGoal?
    ): WeeklyProgress = calculate(
        activityId,
        outcomes.filter { week.contains(it.date) },
        goal
    )

    fun calculate(
        activityId: String,
        outcomes: Iterable<DailyOutcome>,
        goal: WeeklyGoal?
    ): WeeklyProgress {
        require(goal == null || goal.activityId == activityId)
        val yesDays = outcomes.asSequence()
            .filter { it.activityId == activityId && it.value }
            .map { it.date }
            .distinct()
            .count()

        val isGoalMet = when (goal?.mode) {
            GoalMode.MINIMUM -> yesDays >= goal.targetDays
            GoalMode.MAXIMUM -> yesDays <= goal.targetDays
            null -> null
        }

        return WeeklyProgress(
            yesDays = yesDays,
            goalMode = goal?.mode,
            targetDays = goal?.targetDays,
            isGoalMet = isGoalMet
        )
    }
}