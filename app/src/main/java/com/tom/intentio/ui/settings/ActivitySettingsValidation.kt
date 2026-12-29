package com.tom.intentio.ui.settings

import com.tom.intentio.domain.GoalMode

enum class ActivitySettingsError {
    NAME_REQUIRED,
    CATEGORY_REQUIRED,
    INVALID_TARGET
}

fun validateActivitySettings(
    name: String,
    categoryId: String?,
    goalMode: GoalMode?,
    targetDays: String
): ActivitySettingsError? = when {
    name.isBlank() -> ActivitySettingsError.NAME_REQUIRED
    categoryId.isNullOrBlank() -> ActivitySettingsError.CATEGORY_REQUIRED
    goalMode != null && (targetDays.toIntOrNull()?.let { it >= 0 } != true) ->
        ActivitySettingsError.INVALID_TARGET
    else -> null
}