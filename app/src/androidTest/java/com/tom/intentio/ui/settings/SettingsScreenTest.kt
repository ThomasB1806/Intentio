package com.tom.intentio.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.RoomTrackingRepository
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.export.AndroidTrackingDataSharer
import com.tom.intentio.data.export.TrackingDataSharer
import com.tom.intentio.data.local.IntentioDatabase
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.WeeklyGoal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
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
    fun createsCategoryAndActivityAndPreventsCategoryDeletion() {
        runBlocking {
            composeRule.setContent { MaterialTheme { SettingsScreen(repository) } }
            composeRule.onNodeWithText("Add category").performClick()
            composeRule.onNodeWithTag("category-name").performTextInput("Sport")
            composeRule.onNodeWithTag("category-save").performClick()
            composeRule.waitForIdle()
            val categoryId = repository.observeCategories().first().single().id
            composeRule.onNodeWithText("0 activities").assertIsDisplayed()

            composeRule.onNodeWithTag("add-activity").performClick()
            composeRule.onNodeWithTag("activity-name").performTextInput("Cycling")
            composeRule.onNodeWithTag("activity-category-$categoryId").performClick()
            composeRule.onNodeWithTag("goal-mode-minimum").performClick()
            composeRule.onNodeWithTag("goal-target").performTextInput("2")
            composeRule.onNodeWithTag("activity-save").performClick()
            composeRule.waitForIdle()
            val activityId = repository.observeActivities().first().single().id

            composeRule.onNodeWithText("Cycling").assertIsDisplayed()
            composeRule.onNodeWithText("1 activity").assertIsDisplayed()
            composeRule.onNodeWithText("Minimum 2 days per week").assertIsDisplayed()
            composeRule.onNodeWithTag("delete-category-$categoryId").assertIsNotEnabled()

            composeRule.onNodeWithTag("edit-activity-$activityId").performClick()
            composeRule.onNodeWithTag("activity-name").performTextClearance()
            composeRule.onNodeWithTag("activity-name").performTextInput("Bike")
            composeRule.onNodeWithTag("activity-save").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Bike").assertIsDisplayed()
            composeRule.onNodeWithText("Minimum 2 days per week").assertIsDisplayed()
        }
    }

    @Test
    fun categoryNamesPreserveGermanUmlauts() {
        composeRule.setContent { MaterialTheme { SettingsScreen(repository) } }

        composeRule.onNodeWithText("Add category").performClick()
        composeRule.onNodeWithTag("category-name").performTextInput("Ernährung")
        composeRule.onNodeWithTag("category-save").performClick()
        composeRule.waitForIdle()

        val category = runBlocking { repository.observeCategories().first().single() }
        assertEquals("Ernährung", category.name)
        composeRule.onNodeWithText("Ernährung").assertIsDisplayed()
    }

    @Test
    fun categoryIconCanBeSelectedAndRetainedWhenEditing() {
        composeRule.setContent { MaterialTheme { SettingsScreen(repository) } }

        composeRule.onNodeWithText("Add category").performClick()
        composeRule.onNodeWithTag("category-name").performTextInput("Health")
        composeRule.onNodeWithTag("category-icon-star").performClick()
        composeRule.onNodeWithTag("category-icon-star").assertIsSelected()
        composeRule.onNodeWithTag("category-icon-heart").performClick()
        composeRule.onNodeWithTag("category-icon-heart").assertIsSelected()
        composeRule.onNodeWithTag("category-save").performClick()
        composeRule.waitForIdle()

        val category = runBlocking { repository.observeCategories().first().single() }
        assertEquals("heart", category.iconKey)
        composeRule.onNodeWithContentDescription("Health category icon").assertIsDisplayed()

        composeRule.onNodeWithTag("edit-category-${category.id}").performClick()
        composeRule.onNodeWithTag("category-icon-running").performClick()
        composeRule.onNodeWithTag("category-icon-running").assertIsSelected()
        composeRule.onNodeWithTag("category-save").performClick()
        composeRule.waitForIdle()

        assertEquals(
            "running",
            runBlocking { repository.observeCategories().first().single().iconKey }
        )
    }

    @Test
    fun shareActionInvokesTrackingDataSharer() {
        var shareInvoked = false
        composeRule.setContent {
            MaterialTheme {
                SettingsScreen(
                    repository,
                    trackingDataSharer = TrackingDataSharer { shareInvoked = true }
                )
            }
        }

        composeRule.onNodeWithTag("share-export").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { shareInvoked }
    }

    @Test
    fun shareFailureShowsRecoverableError() {
        composeRule.setContent {
            MaterialTheme {
                SettingsScreen(
                    repository,
                    trackingDataSharer = TrackingDataSharer {
                        throw IllegalStateException("Share failed")
                    }
                )
            }
        }

        composeRule.onNodeWithTag("share-export").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("share-export-error")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("share-export-error").assertIsDisplayed()
        composeRule.onNodeWithTag("share-export").assertIsDisplayed()
    }

    @Test
    fun completeShareFlowCreatesChooserFileWithoutChangingTrackingData() = runBlocking {
        val categoryId = repository.createCategory("Health", "heart")
        val activityId = repository.createActivity("Exercise", categoryId)
        val date = java.time.LocalDate.parse("2026-12-30")
        repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MINIMUM, 2))
        repository.recordOutcome(activityId, date)
        val beforeShare = repository.exportSnapshot()
        var launchedIntent: Intent? = null
        val context = composeRule.activity
        val sharer = AndroidTrackingDataSharer(context, repository) { launchedIntent = it }

        sharer.share()

        assertEquals(beforeShare, repository.exportSnapshot())
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            context.packageManager.checkPermission(Manifest.permission.INTERNET, context.packageName)
        )
        val chooser = launchedIntent ?: throw AssertionError("Expected chooser launch")
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        val sendIntent = chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        val exportUri = sendIntent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)!!
        val exportJson = context.contentResolver.openInputStream(exportUri)
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
            ?: throw AssertionError("Expected readable export content")
        val document = JSONObject(exportJson)
        assertEquals(categoryId, document.getJSONArray("categories").getJSONObject(0).getString("id"))
        assertEquals(activityId, document.getJSONArray("activities").getJSONObject(0).getString("id"))
        assertEquals(activityId, document.getJSONArray("weeklyGoals").getJSONObject(0).getString("activityId"))
        assertEquals(date.toString(), document.getJSONArray("dailyOutcomes").getJSONObject(0).getString("date"))
    }

    @Test
    fun rejectsTargetOutsideSupportedIntegerRange() {
        runBlocking {
            val categoryId = repository.createCategory("Health")
            composeRule.setContent { MaterialTheme { SettingsScreen(repository) } }

            composeRule.onNodeWithTag("add-activity").performClick()
            composeRule.onNodeWithTag("activity-name").performTextInput("Alcohol")
            composeRule.onNodeWithTag("activity-category-$categoryId").performClick()
            composeRule.onNodeWithTag("goal-mode-maximum").assertIsDisplayed()
            composeRule.onNodeWithTag("goal-mode-maximum").performClick()
            composeRule.onNodeWithTag("goal-mode-maximum").assertIsSelected()
            composeRule.onNodeWithTag("goal-target")
                .performTextInput("999999999999999999999")
            composeRule.onNodeWithTag("activity-save").performClick()

            composeRule.onNodeWithText("Enter a whole number of 0 or more.").assertIsDisplayed()
            assertTrue(repository.observeActivities().first().isEmpty())
        }
    }

    @Test
    fun emptyCategoryCanBeDeleted() {
        composeRule.setContent { MaterialTheme { SettingsScreen(repository) } }

        composeRule.onNodeWithText("Add category").performClick()
        composeRule.onNodeWithTag("category-name").performTextInput("Temporary")
        composeRule.onNodeWithTag("category-save").performClick()
        composeRule.waitForIdle()

        val category = runBlocking { repository.observeCategories().first().single() }
        composeRule.onNodeWithTag("delete-category-${category.id}").performClick()
        composeRule.waitForIdle()

        assertTrue(runBlocking { repository.observeCategories().first().isEmpty() })
    }
}