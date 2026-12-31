package com.tom.intentio.data.export

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tom.intentio.data.ExportedDailyOutcome
import com.tom.intentio.data.TrackingExportSnapshot
import com.tom.intentio.domain.Category
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import java.time.Instant
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackingExportJsonTest {
    @Test
    fun serializesEveryRecordFieldAndRelationship() {
        val snapshot = TrackingExportSnapshot(
            categories = listOf(Category("category-1", "Health", "heart")),
            activities = listOf(
                TrackedActivity(
                    "activity-1",
                    "category-1",
                    "Exercise",
                    LocalDate.parse("2026-12-20")
                )
            ),
            goals = listOf(WeeklyGoal("activity-1", GoalMode.MAXIMUM, 3)),
            outcomes = listOf(
                ExportedDailyOutcome(
                    "outcome-1",
                    "activity-1",
                    LocalDate.parse("2026-12-21"),
                    false
                )
            )
        )
        val exportedAt = Instant.parse("2026-12-31T12:00:00Z")

        val document = JSONObject(TrackingExportJson.serialize(snapshot, exportedAt))

        assertEquals(1, document.getInt("formatVersion"))
        assertEquals(exportedAt.toString(), document.getString("exportedAt"))
        val category = document.getJSONArray("categories").getJSONObject(0)
        assertEquals("category-1", category.getString("id"))
        assertEquals("Health", category.getString("name"))
        assertEquals("heart", category.getString("iconKey"))
        val activity = document.getJSONArray("activities").getJSONObject(0)
        assertEquals("activity-1", activity.getString("id"))
        assertEquals("category-1", activity.getString("categoryId"))
        assertEquals("Exercise", activity.getString("name"))
        assertEquals("2026-12-20", activity.getString("createdDate"))
        val goal = document.getJSONArray("weeklyGoals").getJSONObject(0)
        assertEquals("activity-1", goal.getString("activityId"))
        assertEquals("MAXIMUM", goal.getString("mode"))
        assertEquals(3, goal.getInt("targetDays"))
        val outcome = document.getJSONArray("dailyOutcomes").getJSONObject(0)
        assertEquals("outcome-1", outcome.getString("id"))
        assertEquals("activity-1", outcome.getString("activityId"))
        assertEquals("2026-12-21", outcome.getString("date"))
        assertEquals(false, outcome.getBoolean("value"))
    }

    @Test
    fun serializesEmptyCollectionsAsEmptyArrays() {
        val document = JSONObject(
            TrackingExportJson.serialize(
                TrackingExportSnapshot(emptyList(), emptyList(), emptyList(), emptyList()),
                Instant.parse("2026-12-31T12:00:00Z")
            )
        )

        assertEquals(0, document.getJSONArray("categories").length())
        assertEquals(0, document.getJSONArray("activities").length())
        assertEquals(0, document.getJSONArray("weeklyGoals").length())
        assertEquals(0, document.getJSONArray("dailyOutcomes").length())
    }
}
