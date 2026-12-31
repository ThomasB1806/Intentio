package com.tom.intentio

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tom.intentio.domain.DailyOutcome
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityPersistenceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coreFlowNavigatesAndPersistsOutcomeAcrossActivityRecreation() {
        val application = composeRule.activity.application as IntentioApplication
        val repository = application.trackingRepository
        val categoryName = "Category-${UUID.randomUUID()}"
        val activityName = "Activity-${UUID.randomUUID()}"

        composeRule.onNodeWithTag("nav-settings").performClick()
        composeRule.onNodeWithTag("nav-settings").assertIsSelected()
        composeRule.onNodeWithText("Add category").performClick()
        composeRule.onNodeWithTag("category-name").performTextInput(categoryName)
        composeRule.onNodeWithTag("category-save").performClick()
        composeRule.waitForIdle()
        val categoryId = runBlocking {
            repository.observeCategories().first().single { it.name == categoryName }.id
        }

        composeRule.onNodeWithTag("add-activity").performClick()
        composeRule.onNodeWithTag("activity-name").performTextInput(activityName)
        composeRule.onNodeWithTag("activity-category-$categoryId").performClick()
        composeRule.onNodeWithTag("activity-save").performClick()
        composeRule.waitForIdle()
        val activityId = runBlocking {
            repository.observeActivities().first().single { it.name == activityName }.id
        }

        composeRule.onNodeWithTag("nav-daily").performClick()
        composeRule.onNodeWithTag("nav-daily").assertIsSelected()
        composeRule.onNodeWithTag("outcome-$activityId-yes").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("outcome-$activityId-yes").assertIsSelected()
        val storedOutcome = runBlocking {
            repository.observeOutcomesForDate(LocalDate.now()).first()
                .singleOrNull { it.activityId == activityId }
        }
        assertTrue(storedOutcome is DailyOutcome)

        composeRule.onNodeWithTag("nav-reports").performClick()
        composeRule.onNodeWithTag("nav-reports").assertIsSelected()
        composeRule.onNodeWithTag("report-period-title").assertIsDisplayed()
    }
}