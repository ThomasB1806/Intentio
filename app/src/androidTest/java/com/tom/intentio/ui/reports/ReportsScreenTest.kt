package com.tom.intentio.ui.reports

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.RoomTrackingRepository
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.local.IntentioDatabase
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.WeeklyGoal
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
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
            repository.setGoal(goalActivityId, WeeklyGoal(goalActivityId, GoalMode.MINIMUM, 1))
            repository.recordOutcome(activityId, LocalDate.parse("2021-11-29"), true)
            repository.recordOutcome(activityId, LocalDate.parse("2022-01-02"), true)
            repository.recordOutcome(goalActivityId, LocalDate.parse("2021-12-15"), true)
        }
        composeRule.setContent {
            MaterialTheme { ReportsScreen(repository, initialDate = initialDate) }
        }

        composeRule.onNodeWithTag("report-month-mode").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("report-period-title").assertTextEquals("2021-12")
        composeRule.onNodeWithTag("week-2021-11-29").assertIsDisplayed()
        composeRule.onNodeWithTag("week-2021-12-27").assertIsDisplayed()
        composeRule.onNodeWithTag("count-$activityId-2021-11-29").assertTextEquals("1 day")
        composeRule.onNodeWithTag("count-$activityId-2021-12-27").assertTextEquals("1 day")
        composeRule.onNodeWithTag("status-$goalActivityId-2021-12-13")
            .assertTextEquals("Achieved")
    }
}