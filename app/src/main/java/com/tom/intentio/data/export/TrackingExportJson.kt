package com.tom.intentio.data.export

import com.tom.intentio.data.TrackingExportSnapshot
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

object TrackingExportJson {
    fun serialize(
        snapshot: TrackingExportSnapshot,
        exportedAt: Instant = Instant.now()
    ): String {
        val categories = JSONArray().apply {
            snapshot.categories.forEach { category ->
                put(
                    JSONObject()
                        .put("id", category.id)
                        .put("name", category.name)
                        .put("iconKey", category.iconKey)
                )
            }
        }
        val activities = JSONArray().apply {
            snapshot.activities.forEach { activity ->
                put(
                    JSONObject()
                        .put("id", activity.id)
                        .put("categoryId", activity.categoryId)
                        .put("name", activity.name)
                        .put("createdDate", activity.createdDate.toString())
                )
            }
        }
        val goals = JSONArray().apply {
            snapshot.goals.forEach { goal ->
                put(
                    JSONObject()
                        .put("activityId", goal.activityId)
                        .put("mode", goal.mode.name)
                        .put("targetDays", goal.targetDays)
                )
            }
        }
        val outcomes = JSONArray().apply {
            snapshot.outcomes.forEach { outcome ->
                put(
                    JSONObject()
                        .put("id", outcome.id)
                        .put("activityId", outcome.activityId)
                        .put("date", outcome.date.toString())
                        .put("value", outcome.value)
                )
            }
        }

        return JSONObject()
            .put("formatVersion", 1)
            .put("exportedAt", exportedAt.toString())
            .put("categories", categories)
            .put("activities", activities)
            .put("weeklyGoals", goals)
            .put("dailyOutcomes", outcomes)
            .toString(2)
    }
}
