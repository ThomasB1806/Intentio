package com.tom.intentio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeColorContrastTest {
    @Test
    fun lightAndDarkTextColorsMeetAccessibleContrast() {
        listOf(intentioLightColorScheme(), intentioDarkColorScheme()).forEach { scheme ->
            assertContrast(scheme.onSurface, scheme.surface)
            assertContrast(scheme.onSurfaceVariant, scheme.surfaceVariant)
            assertContrast(scheme.onPrimary, scheme.primary)
            assertContrast(scheme.onPrimaryContainer, scheme.primaryContainer)
        }
    }

    private fun assertContrast(foreground: Color, background: Color) {
        val foregroundLuminance = foreground.luminance()
        val backgroundLuminance = background.luminance()
        val lighter = maxOf(foregroundLuminance, backgroundLuminance)
        val darker = minOf(foregroundLuminance, backgroundLuminance)
        assertTrue((lighter + 0.05f) / (darker + 0.05f) >= 4.5f)
    }
}