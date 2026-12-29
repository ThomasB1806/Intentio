package com.tom.intentio.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyProgressCalculatorTest {
    private val activityId = "fitness"

    @Test
    fun minimumGoalUsesInclusiveThreshold() {
        val goal = WeeklyGoal(activityId, GoalMode.MINIMUM, 2)

        assertFalse(WeeklyProgressCalculator.calculate(activityId, outcomes(1), goal).isGoalMet!!)
        assertTrue(WeeklyProgressCalculator.calculate(activityId, outcomes(2), goal).isGoalMet!!)
    }

    @Test
    fun maximumGoalUsesInclusiveThreshold() {
        val goal = WeeklyGoal(activityId, GoalMode.MAXIMUM, 2)

        assertTrue(WeeklyProgressCalculator.calculate(activityId, outcomes(2), goal).isGoalMet!!)
        assertFalse(WeeklyProgressCalculator.calculate(activityId, outcomes(3), goal).isGoalMet!!)
    }

    @Test
    fun zeroTargetsAreSupported() {
        val noMinimum = WeeklyGoal(activityId, GoalMode.MINIMUM, 0)
        val noMaximum = WeeklyGoal(activityId, GoalMode.MAXIMUM, 0)

        assertTrue(WeeklyProgressCalculator.calculate(activityId, emptyList(), noMinimum).isGoalMet!!)
        assertTrue(WeeklyProgressCalculator.calculate(activityId, emptyList(), noMaximum).isGoalMet!!)
        assertFalse(WeeklyProgressCalculator.calculate(activityId, outcomes(1), noMaximum).isGoalMet!!)
    }

    @Test
    fun noGoalShowsCountWithoutStatus() {
        val progress = WeeklyProgressCalculator.calculate(activityId, outcomes(2), null)

        assertEquals(2, progress.yesDays)
        assertNull(progress.goalMode)
        assertNull(progress.targetDays)
        assertNull(progress.isGoalMet)
    }

    @Test
    fun onlyDistinctYesDatesForTheActivityCount() {
        val repeatedDate = LocalDate.parse("2026-12-21")
        val outcomes = listOf(
            DailyOutcome("one", activityId, repeatedDate, true),
            DailyOutcome("two", activityId, repeatedDate, true),
            DailyOutcome("no", activityId, repeatedDate.plusDays(1), false),
            DailyOutcome("other", "cycling", repeatedDate.plusDays(2), true)
        )

        assertEquals(1, WeeklyProgressCalculator.calculate(activityId, outcomes, null).yesDays)
    }

    @Test
    fun explicitNoAndUnrecordedDatesBothContributeZero() {
        val explicitNo = DailyOutcome(
            "no",
            activityId,
            LocalDate.parse("2026-12-21"),
            false
        )

        assertEquals(0, WeeklyProgressCalculator.calculate(activityId, listOf(explicitNo), null).yesDays)
        assertEquals(0, WeeklyProgressCalculator.calculate(activityId, emptyList(), null).yesDays)
    }

    private fun outcomes(count: Int): List<DailyOutcome> =
        (0 until count).map { offset ->
            DailyOutcome(
                id = "outcome-$offset",
                activityId = activityId,
                date = LocalDate.parse("2026-12-21").plusDays(offset.toLong()),
                value = true
            )
        }
}