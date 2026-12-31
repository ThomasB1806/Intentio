package com.tom.intentio.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.tom.intentio.domain.DEFAULT_CATEGORY_ICON_KEY
import com.tom.intentio.domain.GoalMode
import java.time.LocalDate

@Entity(tableName = "categories")
data class CategoryRecord(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(defaultValue = "'folder'")
    val iconKey: String = DEFAULT_CATEGORY_ICON_KEY
)

@Entity(
    tableName = "activities",
    foreignKeys = [
        ForeignKey(
            entity = CategoryRecord::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class ActivityRecord(
    @PrimaryKey val id: String,
    val categoryId: String,
    val name: String,
    @ColumnInfo(defaultValue = "'1970-01-01'")
    val createdDate: LocalDate
)

@Entity(
    tableName = "weekly_goals",
    foreignKeys = [
        ForeignKey(
            entity = ActivityRecord::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WeeklyGoalRecord(
    @PrimaryKey val activityId: String,
    val mode: GoalMode,
    val targetDays: Int
)

@Entity(
    tableName = "daily_outcomes",
    foreignKeys = [
        ForeignKey(
            entity = ActivityRecord::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["activityId"]),
        Index(value = ["activityId", "date"], unique = true)
    ]
)
data class DailyOutcomeRecord(
    @PrimaryKey val id: String,
    val activityId: String,
    val date: LocalDate,
    val value: Boolean
)

class TrackingConverters {
    @TypeConverter
    fun goalModeToString(value: GoalMode): String = value.name

    @TypeConverter
    fun stringToGoalMode(value: String): GoalMode = GoalMode.valueOf(value)

    @TypeConverter
    fun localDateToString(value: LocalDate): String = value.toString()

    @TypeConverter
    fun stringToLocalDate(value: String): LocalDate = LocalDate.parse(value)
}