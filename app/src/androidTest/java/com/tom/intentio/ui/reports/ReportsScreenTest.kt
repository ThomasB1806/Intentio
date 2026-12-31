package com.tom.intentio.ui.reports

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.RoomTrackingRepository
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.local.DailyOutcomeRecord
import com.tom.intentio.data.local.IntentioDatabase
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.WeeklyGoal
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportsScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var database: IntentioDatabase
    private lateinit var repository: TrackingRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, IntentioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomTrackingRepository(database)
    }

    @After
    fun tearDown() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.setContentView(android.view.View(activity))
        }
        composeRule.waitForIdle()
        database.close()
    }

    @Test
    fun monthlyReportShowsFullWeeksAndCountsActivitiesWithoutGoals() {
        val initialDate = LocalDate.parse("2021-12-15")
        lateinit var activityId: String
        lateinit var goalActivityId: String
        runBlocking {
            val categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Cycling", categoryId)
            goalActivityId = repository.createActivity("Fitness", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-11-29"))
            setActivityCreationDate(goalActivityId, LocalDate.parse("2021-12-15"))
            repository.setGoal(goalActivityId, WeeklyGoal(goalActivityId, GoalMode.MINIMUM, 1))
            repository.recordOutcome(activityId, LocalDate.parse("2021-11-29"))
            repository.recordOutcome(activityId, LocalDate.parse("2022-01-02"))
            repository.recordOutcome(goalActivityId, LocalDate.parse("2021-12-15"))
        }
        composeRule.setContent {
            MaterialTheme { ReportsScreen(repository, initialDate = initialDate) }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("calendar-week-$activityId-2021-11-29")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("report-period-title").assertTextEquals("December 2021")
        composeRule.onAllNodesWithTag("calendar-week-$activityId-2021-11-29").assertCountEquals(1)
        composeRule.onAllNodesWithTag("calendar-week-$activityId-2021-12-27").assertCountEquals(1)
        composeRule.onNodeWithTag("count-$activityId-2021-11-29")
            .assertTextEquals("1")
            .assertContentDescriptionEquals("1 day")
        composeRule.onNodeWithTag("count-$activityId-2021-12-27")
            .assertTextEquals("1")
            .assertContentDescriptionEquals("1 day")
        composeRule.onAllNodesWithTag("goal-summary-$activityId").assertCountEquals(0)
        composeRule.onAllNodesWithTag("status-$activityId-2021-11-29").assertCountEquals(0)
        composeRule.onNodeWithTag("status-$goalActivityId-2021-12-13")
            .assertContentDescriptionEquals("Weekly goal: Achieved")
        composeRule.onNodeWithContentDescription("Sport category icon")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun monthCalendarShowsCompactRangesAndSevenCellsForBoundaryWeeks() {
        lateinit var activityId: String
        runBlocking {
            val categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Cycling", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-04-26"))
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(repository, initialDate = LocalDate.parse("2021-05-15"))
            }
        }

        val firstMonday = LocalDate.parse("2021-04-26")
        val lastMonday = LocalDate.parse("2021-05-31")
        composeRule.onNodeWithTag("report-period-title").assertTextEquals("May 2021")
        composeRule.onNodeWithTag("week-range-$activityId-$firstMonday")
            .assertTextEquals("26.04 - 02.05")
        composeRule.onNodeWithTag("week-range-$activityId-$lastMonday")
            .assertTextEquals("31.05 - 06.06")

        listOf(firstMonday, lastMonday).forEach { monday ->
            composeRule.onAllNodesWithTag("calendar-week-$activityId-$monday").assertCountEquals(1)
            (0..6).forEach { dayOffset ->
                val date = monday.plusDays(dayOffset.toLong())
                composeRule.onAllNodesWithTag("day-cell-$activityId-$date").assertCountEquals(1)
            }
        }
    }

    @Test
    fun activitySectionsShowYesAndNotRecordedDays() {
        lateinit var activityId: String
        lateinit var secondActivityId: String
        lateinit var categoryId: String
        runBlocking {
            categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Cycling", categoryId)
            secondActivityId = repository.createActivity("Running", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-05-03"))
            setActivityCreationDate(secondActivityId, LocalDate.parse("2021-05-03"))
            repository.recordOutcome(activityId, LocalDate.parse("2021-05-03"))
            database.dailyOutcomeDao().insert(
                DailyOutcomeRecord("legacy-no", activityId, LocalDate.parse("2021-05-04"), false)
            )
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(repository, initialDate = LocalDate.parse("2021-05-15"))
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("report-category-$categoryId")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithTag("report-category-$categoryId").assertCountEquals(1)
        composeRule.onNodeWithTag("toggle-report-category-$categoryId").performClick()
        composeRule.onAllNodesWithTag("activity-$activityId").assertCountEquals(0)
        composeRule.onNodeWithTag("toggle-report-category-$categoryId").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("activity-$activityId")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithTag("activity-$activityId").assertCountEquals(1)
        composeRule.onAllNodesWithTag("activity-$secondActivityId").assertCountEquals(1)
        composeRule.onNodeWithTag("day-cell-$activityId-2021-05-03")
            .assertContentDescriptionEquals("2021-05-03: Yes")
        composeRule.onNodeWithTag("day-cell-$activityId-2021-05-04")
            .assertContentDescriptionEquals("2021-05-04: Not recorded")
        composeRule.onNodeWithTag("day-cell-$secondActivityId-2021-05-03")
            .assertContentDescriptionEquals("2021-05-03: Not recorded")
    }

    @Test
    fun monthlyReportStartsAtCreationWeekAndOmitsOlderMonths() {
        lateinit var activityId: String
        runBlocking {
            val categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Hiking", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-05-05"))
            repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MINIMUM, 2))
            repository.recordOutcome(activityId, LocalDate.parse("2021-05-05"))
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(repository, initialDate = LocalDate.parse("2021-05-15"))
            }
        }

        val creationWeek = LocalDate.parse("2021-05-03")
        composeRule.onAllNodesWithTag("activity-$activityId").assertCountEquals(1)
        composeRule.onAllNodesWithTag("calendar-week-$activityId-2021-04-26")
            .assertCountEquals(0)
        composeRule.onAllNodesWithTag("calendar-week-$activityId-$creationWeek")
            .assertCountEquals(1)
        composeRule.onNodeWithTag("goal-summary-$activityId")
            .assertTextEquals("0 / 5 weeks")
        (0..6).forEach { dayOffset ->
            val date = creationWeek.plusDays(dayOffset.toLong())
            composeRule.onAllNodesWithTag("day-cell-$activityId-$date").assertCountEquals(1)
        }

        composeRule.onNodeWithTag("report-previous").performClick()

        composeRule.onAllNodesWithTag("activity-$activityId").assertCountEquals(0)
        composeRule.onAllNodesWithTag("goal-summary-$activityId").assertCountEquals(0)
    }

    @Test
    fun goalSectionsShowWeeklyResultsAndMonthSummary() {
        lateinit var minimumActivityId: String
        lateinit var maximumActivityId: String
        runBlocking {
            val categoryId = repository.createCategory("Health")
            minimumActivityId = repository.createActivity("Fitness", categoryId)
            maximumActivityId = repository.createActivity("Alcohol", categoryId)
            setActivityCreationDate(minimumActivityId, LocalDate.parse("2021-05-03"))
            setActivityCreationDate(maximumActivityId, LocalDate.parse("2021-05-03"))
            repository.setGoal(
                minimumActivityId,
                WeeklyGoal(minimumActivityId, GoalMode.MINIMUM, 1)
            )
            repository.setGoal(
                maximumActivityId,
                WeeklyGoal(maximumActivityId, GoalMode.MAXIMUM, 1)
            )
            repository.recordOutcome(minimumActivityId, LocalDate.parse("2021-05-03"))
            repository.recordOutcome(maximumActivityId, LocalDate.parse("2021-05-03"))
            repository.recordOutcome(maximumActivityId, LocalDate.parse("2021-05-04"))
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(repository, initialDate = LocalDate.parse("2021-05-15"))
            }
        }

        composeRule.onNodeWithTag("goal-label-$minimumActivityId")
            .assertTextEquals("Minimum 1 day per week")
        composeRule.onNodeWithTag("goal-label-$maximumActivityId")
            .assertTextEquals("Maximum 1 day per week")
        composeRule.onNodeWithTag("goal-summary-$minimumActivityId")
            .assertTextEquals("1 / 5 weeks")
        composeRule.onNodeWithTag("goal-summary-$maximumActivityId")
            .assertTextEquals("4 / 5 weeks")
        composeRule.onNodeWithTag("status-$minimumActivityId-2021-05-03")
            .assertContentDescriptionEquals("Weekly goal: Achieved")
        composeRule.onNodeWithTag("status-$maximumActivityId-2021-05-03")
            .assertContentDescriptionEquals("Weekly goal: Exceeded")
    }

    @Test
    fun reportContentUsesConsistentHorizontalInsets() {
        lateinit var activityId: String
        lateinit var categoryId: String
        runBlocking {
            categoryId = repository.createCategory("Health")
            activityId = repository.createActivity("Fitness", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-05-03"))
            repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MINIMUM, 2))
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(
                    repository,
                    initialDate = LocalDate.parse("2021-05-15"),
                    modifier = Modifier.widthIn(max = 400.dp)
                )
            }
        }

        val weekMonday = LocalDate.parse("2021-05-03")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("status-$activityId-$weekMonday")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val categoryBounds = composeRule.onNodeWithTag("report-category-$categoryId")
            .fetchSemanticsNode().boundsInRoot
        val dateBounds = composeRule.onNodeWithTag("week-range-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val summaryBounds = composeRule.onNodeWithTag("goal-summary-$activityId")
            .fetchSemanticsNode().boundsInRoot
        val resultBounds = composeRule.onNodeWithTag("status-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val legendBounds = composeRule.onNodeWithTag("legend-unrecorded")
            .fetchSemanticsNode().boundsInRoot
        val insetPx = with(composeRule.density) { 16.dp.toPx() }

        assertTrue("Date range should be inset from the card", dateBounds.left - categoryBounds.left >= insetPx - 1f)
        assertTrue("Goal summary should be inset from the card", categoryBounds.right - summaryBounds.right >= insetPx - 1f)
        assertTrue("Weekly result should be inset from the card", categoryBounds.right - resultBounds.right >= insetPx - 1f)
        assertTrue("Goal summary and weekly result should share a trailing edge", kotlin.math.abs(summaryBounds.right - resultBounds.right) <= 1f)
        assertTrue("Legend should align inside the card's leading edge", legendBounds.left - categoryBounds.left >= insetPx - 1f)
    }

    @Test
    fun calendarGridFitsNarrowPhoneWidthWithoutColumnOverlap() {
        lateinit var activityId: String
        lateinit var categoryId: String
        runBlocking {
            categoryId = repository.createCategory("Health")
            activityId = repository.createActivity("Fitness", categoryId)
            setActivityCreationDate(activityId, LocalDate.parse("2021-04-26"))
            repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MINIMUM, 2))
        }
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(
                    repository,
                    initialDate = LocalDate.parse("2021-05-15"),
                    modifier = Modifier.widthIn(max = 320.dp)
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("calendar-header-$activityId")
                .fetchSemanticsNodes().size == 1
        }
        composeRule.onAllNodesWithTag("report-status-legend").assertCountEquals(1)
        composeRule.onNodeWithTag("calendar-header-$activityId").assertIsDisplayed()
        listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su", "Week").forEach { label ->
            composeRule.onAllNodesWithTag("weekday-$activityId-$label").assertCountEquals(1)
        }
        val weekMonday = LocalDate.parse("2021-05-03")
        composeRule.onNodeWithTag("week-range-$activityId-$weekMonday")
            .assertTextEquals("03.05 - 09.05")
        (0..6).forEach { dayOffset ->
            val date = weekMonday.plusDays(dayOffset.toLong())
            composeRule.onAllNodesWithTag("day-cell-$activityId-$date").assertCountEquals(1)
        }
        val categoryBounds = composeRule.onNodeWithTag("report-category-$categoryId")
            .fetchSemanticsNode().boundsInRoot
        val rangeBounds = composeRule.onNodeWithTag("week-range-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val weekRowBounds = composeRule.onNodeWithTag("calendar-week-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val mondayBounds = composeRule.onNodeWithTag("day-cell-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val tuesdayBounds = composeRule.onNodeWithTag("day-cell-$activityId-2021-05-04")
            .fetchSemanticsNode().boundsInRoot
        val sundayBounds = composeRule.onNodeWithTag("day-cell-$activityId-2021-05-09")
            .fetchSemanticsNode().boundsInRoot
        val statusBounds = composeRule.onNodeWithTag("status-$activityId-$weekMonday")
            .fetchSemanticsNode().boundsInRoot
        val insetPx = with(composeRule.density) { 16.dp.toPx() }

        assertTrue(rangeBounds.right <= mondayBounds.left)
        assertTrue("Date range should remain inside the card inset", rangeBounds.left - categoryBounds.left >= insetPx - 1f)
        assertTrue("Day cells should remain inside the card inset", categoryBounds.right - sundayBounds.right >= insetPx - 1f)
        val dayGap = tuesdayBounds.left - mondayBounds.right
        val weeklyStatusGap = statusBounds.left - sundayBounds.right
        assertTrue(
            "Day cells should stay grouped (day gap=$dayGap, result gap=$weeklyStatusGap, " +
                "row width=${weekRowBounds.width}, card width=${categoryBounds.width}, " +
                "card right=${categoryBounds.right}, status right=${statusBounds.right})",
            dayGap < weeklyStatusGap
        )
        assertTrue("Day grid should leave space before the weekly result", weeklyStatusGap > dayGap)
        assertTrue("Weekly status should remain inside the card inset", categoryBounds.right - statusBounds.right >= insetPx - 1f)
        assertTrue("Weekly status should align with the report content edge", weekRowBounds.right - statusBounds.right < 1f)
        assertTrue(sundayBounds.right <= statusBounds.left)
    }

    @Test
    fun monthNavigationCrossesYearBoundaryWithoutWeekOrYearModes() {
        composeRule.setContent {
            MaterialTheme {
                ReportsScreen(repository, initialDate = LocalDate.parse("2021-12-15"))
            }
        }

        composeRule.onNodeWithTag("report-period-title").assertTextEquals("December 2021")
        composeRule.onAllNodesWithTag("report-week-mode").assertCountEquals(0)
        composeRule.onAllNodesWithTag("report-year-mode").assertCountEquals(0)

        composeRule.onNodeWithTag("report-next").performClick()
        composeRule.onNodeWithTag("report-period-title").assertTextEquals("January 2022")
        composeRule.onNodeWithTag("report-previous").performClick()
        composeRule.onNodeWithTag("report-period-title").assertTextEquals("December 2021")
        composeRule.onNodeWithTag("report-previous").performClick()
        composeRule.onNodeWithTag("report-period-title").assertTextEquals("November 2021")
    }

    private fun setActivityCreationDate(activityId: String, date: LocalDate) {
        database.openHelper.writableDatabase.execSQL(
            "UPDATE activities SET createdDate = ? WHERE id = ?",
            arrayOf(date.toString(), activityId)
        )
    }
}