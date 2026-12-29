package com.tom.intentio.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.domain.Category
import com.tom.intentio.domain.DailyOutcome
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import com.tom.intentio.domain.WeeklyProgressCalculator
import com.tom.intentio.domain.WeekRange
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ReportsScreen(
    repository: TrackingRepository,
    initialDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    var selectedEpochDay by rememberSaveable { mutableLongStateOf(initialDate.toEpochDay()) }
    var showMonth by rememberSaveable { mutableStateOf(false) }
    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    val weeks = if (showMonth) {
        WeekRange.intersecting(YearMonth.from(selectedDate))
    } else {
        listOf(WeekRange.containing(selectedDate))
    }
    val outcomes by repository.observeOutcomesBetween(
        startDate = weeks.first().monday,
        endDate = weeks.last().sunday
    ).collectAsState(initial = emptyList())
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val activities by repository.observeActivities().collectAsState(initial = emptyList())
    val goals by repository.observeGoals().collectAsState(initial = emptyList())
    val goalsByActivity = goals.associateBy { it.activityId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Progress", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showMonth,
                onClick = { showMonth = false },
                label = { Text("Week") },
                modifier = Modifier.testTag("report-week-mode")
            )
            FilterChip(
                selected = showMonth,
                onClick = { showMonth = true },
                label = { Text("Month") },
                modifier = Modifier.testTag("report-month-mode")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                modifier = Modifier.testTag("report-previous"),
                onClick = {
                    selectedEpochDay = if (showMonth) {
                        selectedDate.minusMonthsPreservingDay(1).toEpochDay()
                    } else {
                        selectedDate.minusWeeks(1).toEpochDay()
                    }
                }
            ) { Text("Previous") }
            Text(
                text = if (showMonth) YearMonth.from(selectedDate).toString()
                else "${weeks.single().monday} - ${weeks.single().sunday}",
                modifier = Modifier.padding(top = 12.dp).testTag("report-period-title"),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                modifier = Modifier.testTag("report-next"),
                onClick = {
                    selectedEpochDay = if (showMonth) {
                        selectedDate.plusMonthsPreservingDay(1).toEpochDay()
                    } else {
                        selectedDate.plusWeeks(1).toEpochDay()
                    }
                }
            ) { Text("Next") }
        }

        if (activities.isEmpty()) {
            Text("No activities to report.")
        } else {
            weeks.forEach { week ->
                WeekReport(
                    week = week,
                    categories = categories,
                    activities = activities,
                    goalsByActivity = goalsByActivity,
                    outcomes = outcomes
                )
            }
        }
    }
}

@Composable
private fun WeekReport(
    week: WeekRange,
    categories: List<Category>,
    activities: List<TrackedActivity>,
    goalsByActivity: Map<String, WeeklyGoal>,
    outcomes: List<DailyOutcome>
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("week-${week.monday}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (week != WeekRange.containing(LocalDate.now())) {
            Text("${week.monday} - ${week.sunday}", style = MaterialTheme.typography.titleMedium)
        }
        categories.forEach { category ->
            val categoryActivities = activities.filter { it.categoryId == category.id }
            if (categoryActivities.isNotEmpty()) {
                Text(category.name, style = MaterialTheme.typography.titleSmall)
                categoryActivities.forEach { activity ->
                    val goal = goalsByActivity[activity.id]
                    val progress = WeeklyProgressCalculator.calculate(
                        activityId = activity.id,
                        week = week,
                        outcomes = outcomes,
                        goal = goal
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(activity.name, modifier = Modifier.weight(1f))
                        Text(
                            text = if (goal == null) "${progress.yesDays} ${progress.yesDays.dayLabel()}"
                            else "${progress.yesDays} / ${goal.targetDays} days",
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("count-${activity.id}-${week.monday}")
                        )
                        progress.statusLabel()?.let { status ->
                            Text(
                                status,
                                modifier = Modifier.testTag("status-${activity.id}-${week.monday}")
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider()
    }
}

private fun com.tom.intentio.domain.WeeklyProgress.statusLabel(): String? = when {
    goalMode == null -> null
    isGoalMet == true && goalMode == GoalMode.MINIMUM -> "Achieved"
    isGoalMet == true -> "Met"
    goalMode == GoalMode.MINIMUM -> "In progress"
    else -> "Exceeded"
}

private fun Int.dayLabel(): String = if (this == 1) "day" else "days"

private fun LocalDate.minusMonthsPreservingDay(months: Long): LocalDate =
    YearMonth.from(this).minusMonths(months).atDay(dayOfMonth.coerceAtMost(
        YearMonth.from(this).minusMonths(months).lengthOfMonth()
    ))

private fun LocalDate.plusMonthsPreservingDay(months: Long): LocalDate =
    YearMonth.from(this).plusMonths(months).atDay(dayOfMonth.coerceAtMost(
        YearMonth.from(this).plusMonths(months).lengthOfMonth()
    ))