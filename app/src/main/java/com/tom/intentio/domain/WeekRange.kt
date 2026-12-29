package com.tom.intentio.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

data class WeekRange(val monday: LocalDate) {
    init {
        require(monday.dayOfWeek == DayOfWeek.MONDAY)
    }

    val sunday: LocalDate
        get() = monday.plusDays(6)

    fun contains(date: LocalDate): Boolean = !date.isBefore(monday) && !date.isAfter(sunday)

    companion object {
        fun containing(date: LocalDate): WeekRange =
            WeekRange(date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)))

        fun intersecting(month: YearMonth): List<WeekRange> {
            val firstMonday = containing(month.atDay(1)).monday
            val lastMonday = containing(month.atEndOfMonth()).monday
            val weeks = mutableListOf<WeekRange>()
            var monday = firstMonday
            while (!monday.isAfter(lastMonday)) {
                weeks += WeekRange(monday)
                monday = monday.plusWeeks(1)
            }
            return weeks
        }
    }
}