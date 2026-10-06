package com.example.capitallog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GreenDarkPrimary,
    onPrimary = GreenDarkOnPrimary,
    primaryContainer = GreenDarkPrimaryContainer,
    onPrimaryContainer = GreenDarkOnPrimaryContainer,
    secondary = GreenDarkSecondary,
    secondaryContainer = GreenDarkSecondaryContainer,
    background = GreenDarkBackground,
    surface = GreenDarkSurface,
    surfaceVariant = GreenDarkSurfaceVariant,
    onSurface = GreenDarkOnSurface,
    onSurfaceVariant = GreenDarkOnSurfaceVariant,
    outline = GreenDarkOutline,
    error = GreenDarkError,
    errorContainer = GreenDarkErrorContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = GreenLightPrimary,
    onPrimary = GreenLightOnPrimary,
    primaryContainer = GreenLightPrimaryContainer,
    onPrimaryContainer = GreenLightOnPrimaryContainer,
    secondary = GreenLightSecondary,
    secondaryContainer = GreenLightSecondaryContainer,
    background = GreenLightBackground,
    surface = GreenLightSurface,
    surfaceVariant = GreenLightSurfaceVariant,
    onSurface = GreenLightOnSurface,
    onSurfaceVariant = GreenLightOnSurfaceVariant,
    outline = GreenLightOutline,
    error = GreenLightError,
    errorContainer = GreenLightErrorContainer,
)

@Composable
fun CapitalLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // One switch applies the matching color scheme to every screen and component.
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
