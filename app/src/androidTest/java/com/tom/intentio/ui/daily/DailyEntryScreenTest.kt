package com.tom.intentio.ui.daily

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.RoomTrackingRepository
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.local.IntentioDatabase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyEntryScreenTest {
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
    fun navigationLoadsAndClearsPositiveDailyOutcome() {
        val date = LocalDate.parse("2026-12-21")
        lateinit var activityId: String
        runBlocking {
            val categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Fitness", categoryId)
            repository.recordOutcome(activityId, date)
        }
        composeRule.setContent {
            MaterialTheme { DailyEntryScreen(repository, initialDate = date) }
        }

        composeRule.onNodeWithContentDescription("Sport category icon").assertIsDisplayed()
        composeRule.onNodeWithTag("outcome-$activityId-yes").assertIsSelected()
        composeRule.onNodeWithTag("outcome-$activityId-unset").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(
            "outcome-$activityId-unset",
            useUnmergedTree = true
        ).assertIsSelected()
        runBlocking { assertTrue(repository.observeOutcomesForDate(date).first().isEmpty()) }

        composeRule.onNodeWithTag("outcome-$activityId-yes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("outcome-$activityId-yes").assertIsSelected()
        runBlocking { assertTrue(repository.observeOutcomesForDate(date).first().isNotEmpty()) }

        composeRule.onNodeWithTag("previous-day").performClick()
        composeRule.onNodeWithTag("selected-date", useUnmergedTree = true)
            .assertTextEquals(date.minusDays(1).format(displayDateFormatter()))
        composeRule.onNodeWithTag("next-day").performClick()
        composeRule.onNodeWithTag("selected-date", useUnmergedTree = true)
            .assertTextEquals(date.format(displayDateFormatter()))
    }

    @Test
    fun notRecordedIsDefaultAndNoControlIsAbsent() {
        val date = LocalDate.parse("2026-12-21")
        lateinit var activityId: String
        lateinit var categoryId: String
        runBlocking {
            categoryId = repository.createCategory("Sport")
            activityId = repository.createActivity("Fitness", categoryId)
        }
        composeRule.setContent {
            MaterialTheme { DailyEntryScreen(repository, initialDate = date) }
        }

        composeRule.onNodeWithTag("category-section-$categoryId").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle-category-$categoryId").performClick()
        composeRule.onAllNodesWithTag("outcome-$activityId-unset").assertCountEquals(0)
        composeRule.onNodeWithTag("toggle-category-$categoryId").performClick()
        composeRule.onNodeWithTag("outcome-$activityId-unset").assertIsSelected()
        composeRule.onAllNodesWithTag("outcome-$activityId-no").assertCountEquals(0)
    }

    @Test
    fun datePickerChangesSelectedDate() {
        val date = LocalDate.parse("2026-12-21")
        composeRule.setContent {
            MaterialTheme { DailyEntryScreen(repository, initialDate = date) }
        }

        composeRule.onNodeWithTag("open-date-picker").performClick()
        composeRule.onNodeWithTag("selected-date-input").performTextClearance()
        composeRule.onNodeWithTag("selected-date-input").performTextInput("2026-12-22")
        composeRule.onNodeWithTag("date-picker-confirm").performClick()

        composeRule.onNodeWithTag("selected-date", useUnmergedTree = true)
            .assertTextEquals(date.plusDays(1).format(displayDateFormatter()))
    }

    private fun displayDateFormatter(): DateTimeFormatter =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())

}