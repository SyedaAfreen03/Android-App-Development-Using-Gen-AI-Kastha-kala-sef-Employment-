package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = WarmTimberSecondary,
    secondary = WarmTimberSecondary,
    tertiary = WarmTimberOutline,
    background = WarmTimberOnBackground,
    surface = WarmTimberOnBackground,
    onPrimary = WarmTimberOnBackground,
    onSecondary = WarmTimberOnBackground,
    onBackground = WarmTimberBackground,
    onSurface = WarmTimberBackground,
    surfaceVariant = WarmTimberTertiary,
    outline = WarmTimberOutline
)

private val LightColorScheme = lightColorScheme(
    primary = WarmTimberPrimary,
    secondary = WarmTimberSecondary,
    tertiary = WarmTimberTertiary,
    background = WarmTimberBackground,
    surface = WarmTimberSurface,
    onPrimary = WarmTimberOnPrimary,
    onSecondary = WarmTimberOnBackground,
    onBackground = WarmTimberOnBackground,
    onSurface = WarmTimberOnBackground,
    surfaceVariant = WarmTimberSurfaceVariant,
    outline = WarmTimberOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false so our custom timber craft theme is used consistently!
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
