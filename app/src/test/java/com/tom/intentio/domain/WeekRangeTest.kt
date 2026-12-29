package com.tom.intentio.domain

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeekRangeTest {
    @Test
    fun mondayAndSundayBelongToTheSameWeek() {
        val monday = LocalDate.parse("2026-12-21")
        val sunday = LocalDate.parse("2026-12-27")
        val week = WeekRange.containing(sunday)

        assertEquals(monday, week.monday)
        assertEquals(sunday, week.sunday)
        assertTrue(week.contains(monday))
        assertTrue(week.contains(sunday))
        assertFalse(week.contains(sunday.plusDays(1)))
    }

    @Test
    fun monthReportsIncludeEveryIntersectingFullWeek() {
        val weeks = WeekRange.intersecting(YearMonth.of(2021, 12))

        assertEquals(5, weeks.size)
        assertEquals(LocalDate.parse("2021-11-29"), weeks.first().monday)
        assertEquals(LocalDate.parse("2021-12-27"), weeks.last().monday)
        assertEquals(LocalDate.parse("2022-01-02"), weeks.last().sunday)
    }

    @Test
    fun firstDayOfYearUsesThePreviousCalendarYearWhenNeeded() {
        val week = WeekRange.containing(LocalDate.parse("2021-01-01"))

        assertEquals(LocalDate.parse("2020-12-28"), week.monday)
        assertEquals(LocalDate.parse("2021-01-03"), week.sunday)
    }

    @Test
    fun weeklyProgressIgnoresOutcomesOutsideTheWeek() {
        val activityId = "fitness"
        val week = WeekRange.containing(LocalDate.parse("2026-12-23"))
        val outcomes = listOf(
            DailyOutcome("inside", activityId, week.monday, true),
            DailyOutcome("before", activityId, week.monday.minusDays(1), true),
            DailyOutcome("after", activityId, week.sunday.plusDays(1), true)
        )

        val progress = WeeklyProgressCalculator.calculate(activityId, week, outcomes, null)

        assertEquals(1, progress.yesDays)
    }
}