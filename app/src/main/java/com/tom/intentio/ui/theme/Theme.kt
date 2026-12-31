package com.tom.intentio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

internal fun intentioDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = IntentioDarkPrimary,
    onPrimary = IntentioDarkOnPrimary,
    primaryContainer = IntentioDarkPrimaryContainer,
    onPrimaryContainer = IntentioDarkOnPrimaryContainer,
    secondary = IntentioDarkSecondary,
    onSecondary = IntentioDarkOnSecondary,
    secondaryContainer = IntentioDarkSecondaryContainer,
    onSecondaryContainer = IntentioDarkOnSecondaryContainer,
    tertiary = IntentioDarkTertiary,
    onTertiary = IntentioDarkOnTertiary,
    error = IntentioDarkError,
    onError = IntentioDarkOnError,
    background = IntentioDarkBackground,
    onBackground = IntentioDarkOnBackground,
    surface = IntentioDarkSurface,
    onSurface = IntentioDarkOnSurface,
    surfaceVariant = IntentioDarkSurfaceVariant,
    onSurfaceVariant = IntentioDarkOnSurfaceVariant,
    outline = IntentioDarkOutline
)

internal fun intentioLightColorScheme(): ColorScheme = lightColorScheme(
    primary = IntentioPrimary,
    onPrimary = IntentioOnPrimary,
    primaryContainer = IntentioPrimaryContainer,
    onPrimaryContainer = IntentioOnPrimaryContainer,
    secondary = IntentioSecondary,
    onSecondary = IntentioOnSecondary,
    secondaryContainer = IntentioSecondaryContainer,
    onSecondaryContainer = IntentioOnSecondaryContainer,
    tertiary = IntentioTertiary,
    onTertiary = IntentioOnTertiary,
    error = IntentioError,
    onError = IntentioOnError,
    background = IntentioBackground,
    onBackground = IntentioOnBackground,
    surface = IntentioSurface,
    onSurface = IntentioOnSurface,
    surfaceVariant = IntentioSurfaceVariant,
    onSurfaceVariant = IntentioOnSurfaceVariant,
    outline = IntentioOutline
)

@Composable
fun IntentioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) intentioDarkColorScheme() else intentioLightColorScheme()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}