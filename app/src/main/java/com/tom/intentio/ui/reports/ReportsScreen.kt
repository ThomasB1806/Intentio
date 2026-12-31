package com.tom.intentio.ui.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.domain.DailyOutcome
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import com.tom.intentio.domain.WeeklyProgressCalculator
import com.tom.intentio.domain.WeekRange
import com.tom.intentio.ui.icons.CategoryIcon
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ReportsScreen(
    repository: TrackingRepository,
    initialDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    var selectedMonthStart by rememberSaveable {
        mutableLongStateOf(YearMonth.from(initialDate).atDay(1).toEpochDay())
    }
    var collapsedCategoryIds by remember { mutableStateOf(emptySet<String>()) }
    val selectedMonth = YearMonth.from(LocalDate.ofEpochDay(selectedMonthStart))
    val weeks = WeekRange.intersecting(selectedMonth)
    val outcomes by repository.observeOutcomesBetween(
        startDate = weeks.first().monday,
        endDate = weeks.last().sunday
    ).collectAsState(initial = emptyList())
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val activities by repository.observeActivities().collectAsState(initial = emptyList())
    val goals by repository.observeGoals().collectAsState(initial = emptyList())
    val goalsByActivity = goals.associateBy { it.activityId }
    val weeksByActivity = activities.associate { activity ->
        val firstWeek = WeekRange.containing(activity.createdDate).monday
        activity.id to weeks.filter { !it.monday.isBefore(firstWeek) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.BarChart,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text("Progress", style = MaterialTheme.typography.headlineMedium)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    modifier = Modifier.testTag("report-previous"),
                    onClick = {
                        selectedMonthStart = selectedMonth.minusMonths(1).atDay(1).toEpochDay()
                    }
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month")
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                    Text(
                        text = selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
                        modifier = Modifier.padding(start = 8.dp).testTag("report-period-title"),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(
                    modifier = Modifier.testTag("report-next"),
                    onClick = {
                        selectedMonthStart = selectedMonth.plusMonths(1).atDay(1).toEpochDay()
                    }
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month")
                }
            }
        }

        if (activities.isEmpty()) {
            Text("No activities to report.")
        } else {
            categories.forEach { category ->
                val categoryActivities = activities.filter {
                    it.categoryId == category.id && weeksByActivity.getValue(it.id).isNotEmpty()
                }
                if (categoryActivities.isNotEmpty()) {
                    val isExpanded = category.id !in collapsedCategoryIds
                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag("report-category-${category.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CategoryIcon(category, modifier = Modifier.size(24.dp))
                                Text(
                                    category.name,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    modifier = Modifier.testTag("toggle-report-category-${category.id}"),
                                    onClick = {
                                        collapsedCategoryIds = if (isExpanded) {
                                            collapsedCategoryIds + category.id
                                        } else {
                                            collapsedCategoryIds - category.id
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess
                                        else Icons.Outlined.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse ${category.name}"
                                        else "Expand ${category.name}"
                                    )
                                }
                            }
                            if (isExpanded) {
                                categoryActivities.forEach { activity ->
                                    ActivityMonthReport(
                                        activity = activity,
                                        weeks = weeksByActivity.getValue(activity.id),
                                        goal = goalsByActivity[activity.id],
                                        outcomes = outcomes
                                    )
                                }
                            }
                        }
                    }
                }
            }
            ReportStatusLegend()
        }
    }
}

@Composable
private fun ReportStatusLegend() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("report-status-legend"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem("Not recorded", MaterialTheme.colorScheme.surfaceVariant, "legend-unrecorded")
        LegendItem("Yes", MaterialTheme.colorScheme.tertiary, "legend-yes")
    }
}

@Composable
private fun LegendItem(label: String, color: Color, tag: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
                .testTag(tag)
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ActivityMonthReport(
    activity: TrackedActivity,
    weeks: List<WeekRange>,
    goal: WeeklyGoal?,
    outcomes: List<DailyOutcome>
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        val metrics = if (maxWidth < 250.dp) compactReportCalendarMetrics
        else standardReportCalendarMetrics
        ActivityMonthReportContent(activity, weeks, goal, outcomes, metrics)
    }
}

@Composable
private fun ActivityMonthReportContent(
    activity: TrackedActivity,
    weeks: List<WeekRange>,
    goal: WeeklyGoal?,
    outcomes: List<DailyOutcome>,
    metrics: ReportCalendarMetrics
) {
    val progressByWeek = weeks.associateWith { week ->
        WeeklyProgressCalculator.calculate(
            activityId = activity.id,
            week = week,
            outcomes = outcomes,
            goal = goal
        )
    }
    val metWeeks = progressByWeek.values.count { it.isGoalMet == true }
    Column(
        modifier = Modifier.fillMaxWidth().testTag("activity-${activity.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(activity.name, style = MaterialTheme.typography.titleMedium)
                goal?.let {
                    Text(
                        it.description(),
                        modifier = Modifier.testTag("goal-label-${activity.id}"),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            if (goal != null) {
                Text(
                    "$metWeeks / ${weeks.size} weeks",
                    modifier = Modifier.testTag("goal-summary-${activity.id}"),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().testTag("calendar-header-${activity.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(metrics.dateColumnWidth))
            Row(horizontalArrangement = Arrangement.spacedBy(metrics.daySpacing)) {
                listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { dayLabel ->
                    Box(modifier = Modifier.size(metrics.dayCellSize), contentAlignment = Alignment.Center) {
                        Text(
                            dayLabel,
                            modifier = Modifier.testTag("weekday-${activity.id}-$dayLabel"),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.width(metrics.resultColumnWidth), contentAlignment = Alignment.Center) {
                Text(
                    "Week",
                    modifier = Modifier.testTag("weekday-${activity.id}-Week"),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        val outcomesByDate = outcomes
            .asSequence()
            .filter { it.activityId == activity.id }
            .associateBy { it.date }
        weeks.forEach { week ->
            val progress = progressByWeek.getValue(week)
            Row(
                modifier = Modifier.fillMaxWidth().testTag("calendar-week-${activity.id}-${week.monday}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "${week.monday.format(WEEK_DATE_FORMAT)} - ${week.sunday.format(WEEK_DATE_FORMAT)}",
                    modifier = Modifier.width(metrics.dateColumnWidth).testTag("week-range-${activity.id}-${week.monday}"),
                    style = MaterialTheme.typography.labelSmall
                )
                Row(
                    modifier = Modifier.testTag("day-grid-${activity.id}-${week.monday}"),
                    horizontalArrangement = Arrangement.spacedBy(metrics.daySpacing)
                ) {
                    (0..6).forEach { dayOffset ->
                        val date = week.monday.plusDays(dayOffset.toLong())
                        val outcome = outcomesByDate[date]
                        val (statusLabel, statusColor) = if (outcome != null) {
                            "Yes" to MaterialTheme.colorScheme.tertiary
                        } else {
                            "Not recorded" to MaterialTheme.colorScheme.surfaceVariant
                        }
                        Box(
                            modifier = Modifier
                                .size(metrics.dayCellSize)
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor)
                                .semantics {
                                    contentDescription = "${date}: $statusLabel"
                                }
                                .testTag("day-cell-${activity.id}-$date")
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (goal == null) {
                    Text(
                        progress.yesDays.toString(),
                        modifier = Modifier
                            .width(metrics.resultColumnWidth)
                            .semantics {
                                contentDescription = "${progress.yesDays} ${progress.yesDays.dayLabel()}"
                            }
                            .testTag("count-${activity.id}-${week.monday}"),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                } else {
                    val status = progress.statusLabel() ?: "No status"
                    Box(
                        modifier = Modifier
                            .width(metrics.resultColumnWidth)
                            .semantics { contentDescription = "Weekly goal: $status" }
                            .testTag("status-${activity.id}-${week.monday}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (progress.isGoalMet == true) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.error
                                )
                        )
                    }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
    }
}

private data class ReportCalendarMetrics(
    val dateColumnWidth: androidx.compose.ui.unit.Dp,
    val dayCellSize: androidx.compose.ui.unit.Dp,
    val daySpacing: androidx.compose.ui.unit.Dp,
    val resultColumnWidth: androidx.compose.ui.unit.Dp
)

private val standardReportCalendarMetrics = ReportCalendarMetrics(
    dateColumnWidth = 68.dp,
    dayCellSize = 18.dp,
    daySpacing = 4.dp,
    resultColumnWidth = 32.dp
)

private val compactReportCalendarMetrics = ReportCalendarMetrics(
    dateColumnWidth = 64.dp,
    dayCellSize = 16.dp,
    daySpacing = 3.dp,
    resultColumnWidth = 28.dp
)

private fun com.tom.intentio.domain.WeeklyProgress.statusLabel(): String? = when {
    goalMode == null -> null
    isGoalMet == true && goalMode == GoalMode.MINIMUM -> "Achieved"
    isGoalMet == true -> "Met"
    goalMode == GoalMode.MINIMUM -> "In progress"
    else -> "Exceeded"
}

private fun Int.dayLabel(): String = if (this == 1) "day" else "days"

private fun WeeklyGoal.description(): String = when (mode) {
    GoalMode.MINIMUM -> "Minimum $targetDays ${targetDays.dayLabel()} per week"
    GoalMode.MAXIMUM -> "Maximum $targetDays ${targetDays.dayLabel()} per week"
}

private val WEEK_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM", Locale.ENGLISH)
