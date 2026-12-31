package com.tom.intentio.data

import androidx.room.Room
import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom.intentio.data.local.DailyOutcomeRecord
import com.tom.intentio.data.local.IntentioDatabase
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.WeeklyGoal
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackingRepositoryTest {
    private lateinit var database: IntentioDatabase
    private lateinit var repository: TrackingRepository

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, IntentioDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomTrackingRepository(database)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun categoryWithActivitiesCannotBeDeleted() = runBlocking {
        val categoryId = repository.createCategory("Sport")
        repository.createActivity("Fitness", categoryId)

        assertFalse(repository.deleteCategory(categoryId))
        assertEquals("Sport", repository.observeCategories().first().single().name)
    }

    @Test
    fun activityCreationDateIsRecordedAndPreservedWhenEdited() = runBlocking {
        val originalCategoryId = repository.createCategory("Sport")
        val updatedCategoryId = repository.createCategory("Outdoor")
        val dateBeforeCreation = LocalDate.now()
        val activityId = repository.createActivity("Hiking", originalCategoryId)
        val createdActivity = repository.observeActivities().first().single()
        val dateAfterCreation = LocalDate.now()

        assertTrue(!createdActivity.createdDate.isBefore(dateBeforeCreation))
        assertTrue(!createdActivity.createdDate.isAfter(dateAfterCreation))

        repository.updateActivity(activityId, "Mountain hiking", updatedCategoryId)

        val editedActivity = repository.observeActivities().first().single()
        assertEquals("Mountain hiking", editedActivity.name)
        assertEquals(updatedCategoryId, editedActivity.categoryId)
        assertEquals(createdActivity.createdDate, editedActivity.createdDate)
    }

    @Test
    fun positiveOutcomeUpdateKeepsOneRecordAndItsStableId() = runBlocking {
        val categoryId = repository.createCategory("Health")
        val activityId = repository.createActivity("Alcohol", categoryId)
        val date = LocalDate.parse("2026-12-25")

        repository.recordOutcome(activityId, date)
        val firstRecord = repository.observeOutcomesForDate(date).first().single()
        repository.recordOutcome(activityId, date)
        val updatedRecord = repository.observeOutcomesForDate(date).first().single()

        assertEquals(firstRecord.id, updatedRecord.id)
        assertEquals(date, updatedRecord.date)
        assertEquals(1, repository.observeOutcomesForDate(date).first().size)
    }

    @Test
    fun legacyNegativeOutcomesAreHiddenAndCanBeReplacedByYes() = runBlocking {
        val categoryId = repository.createCategory("Health")
        val activityId = repository.createActivity("Alcohol", categoryId)
        val date = LocalDate.parse("2026-12-25")
        database.dailyOutcomeDao().insert(
            DailyOutcomeRecord("legacy-no", activityId, date, false)
        )

        assertTrue(repository.observeOutcomesForDate(date).first().isEmpty())

        repository.recordOutcome(activityId, date)
        val positiveOutcome = repository.observeOutcomesForDate(date).first().single()
        assertEquals(date, positiveOutcome.date)

        repository.clearOutcome(activityId, date)
        assertTrue(repository.observeOutcomesForDate(date).first().isEmpty())
    }

    @Test
    fun updatingAndRemovingGoalPreservesOutcomes() = runBlocking {
        val categoryId = repository.createCategory("Sport")
        val activityId = repository.createActivity("Fitness", categoryId)
        val date = LocalDate.parse("2026-12-21")
        repository.recordOutcome(activityId, date)

        repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MINIMUM, 2))
        repository.setGoal(activityId, WeeklyGoal(activityId, GoalMode.MAXIMUM, 3))
        assertEquals(3, repository.observeGoals().first().single().targetDays)

        repository.setGoal(activityId, null)
        assertTrue(repository.observeGoals().first().isEmpty())
        assertNotNull(repository.observeOutcomesForDate(date).first().singleOrNull())
    }

    @Test
    fun exportSnapshotIncludesEveryRecordInStableOrder() = runBlocking {
        val laterCategoryId = repository.createCategory("Later", "heart")
        val earlierCategoryId = repository.createCategory("Earlier", "folder")
        val firstActivityId = repository.createActivity("First", earlierCategoryId)
        val secondActivityId = repository.createActivity("Second", laterCategoryId)
        val positiveDate = LocalDate.parse("2026-12-29")
        val legacyDate = LocalDate.parse("2026-12-30")
        repository.setGoal(firstActivityId, WeeklyGoal(firstActivityId, GoalMode.MINIMUM, 2))
        repository.setGoal(secondActivityId, WeeklyGoal(secondActivityId, GoalMode.MAXIMUM, 4))
        repository.recordOutcome(firstActivityId, positiveDate)
        database.dailyOutcomeDao().insert(
            DailyOutcomeRecord("legacy-outcome", secondActivityId, legacyDate, false)
        )

        val snapshot = repository.exportSnapshot()

        assertEquals(
            listOf(earlierCategoryId, laterCategoryId).sorted(),
            snapshot.categories.map { it.id }
        )
        assertEquals(
            listOf(firstActivityId, secondActivityId).sorted(),
            snapshot.activities.map { it.id }
        )
        assertEquals(
            listOf(firstActivityId, secondActivityId).sorted(),
            snapshot.goals.map { it.activityId }
        )
        assertEquals(listOf(positiveDate, legacyDate), snapshot.outcomes.map { it.date })
        assertEquals(listOf(true, false), snapshot.outcomes.map { it.value })
        assertEquals("heart", snapshot.categories.first { it.id == laterCategoryId }.iconKey)
        assertEquals(laterCategoryId, snapshot.activities.first { it.id == secondActivityId }.categoryId)
        val secondGoal = snapshot.goals.first { it.activityId == secondActivityId }
        assertEquals(GoalMode.MAXIMUM, secondGoal.mode)
        assertEquals(4, secondGoal.targetDays)
        assertEquals("legacy-outcome", snapshot.outcomes.last().id)
        assertEquals(secondActivityId, snapshot.outcomes.last().activityId)
    }

    @Test
    fun exportSnapshotReturnsEmptyCollectionsForEmptyDatabase() = runBlocking {
        val snapshot = repository.exportSnapshot()

        assertTrue(snapshot.categories.isEmpty())
        assertTrue(snapshot.activities.isEmpty())
        assertTrue(snapshot.goals.isEmpty())
        assertTrue(snapshot.outcomes.isEmpty())
    }

    @Test
    fun activityMustReferenceAnExistingCategory() = runBlocking {
        var rejected = false
        try {
            repository.createActivity("Riding", "missing-category")
        } catch (_: SQLiteConstraintException) {
            rejected = true
        }

        assertTrue(rejected)
        assertTrue(repository.observeActivities().first().isEmpty())
    }
}