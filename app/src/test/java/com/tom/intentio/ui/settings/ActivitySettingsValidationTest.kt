package com.tom.intentio.ui.settings

import com.tom.intentio.domain.GoalMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActivitySettingsValidationTest {
    @Test
    fun noGoalDoesNotRequireATarget() {
        assertNull(validateActivitySettings("Cycling", "sport", null, ""))
    }

    @Test
    fun minimumAndMaximumRequireNonNegativeIntegerTargets() {
        assertNull(validateActivitySettings("Fitness", "sport", GoalMode.MINIMUM, "0"))
        assertNull(validateActivitySettings("Alcohol", "health", GoalMode.MAXIMUM, "2"))
        assertEquals(
            ActivitySettingsError.INVALID_TARGET,
            validateActivitySettings("Fitness", "sport", GoalMode.MINIMUM, "-1")
        )
        assertEquals(
            ActivitySettingsError.INVALID_TARGET,
            validateActivitySettings("Fitness", "sport", GoalMode.MINIMUM, "1.5")
        )
    }

    @Test
    fun activityRequiresNameAndCategory() {
        assertEquals(
            ActivitySettingsError.NAME_REQUIRED,
            validateActivitySettings(" ", "sport", null, "")
        )
        assertEquals(
            ActivitySettingsError.CATEGORY_REQUIRED,
            validateActivitySettings("Cycling", null, null, "")
        )
    }
}