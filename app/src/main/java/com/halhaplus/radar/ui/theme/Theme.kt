package com.halhaplus.radar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val RadarDarkColorScheme = darkColorScheme(
    primary = RadarPrimary,
    onPrimary = RadarOnPrimary,
    primaryContainer = RadarPrimaryContainer,
    onPrimaryContainer = RadarOnPrimaryContainer,
    secondary = RadarSecondary,
    onSecondary = RadarOnSecondary,
    secondaryContainer = RadarSecondaryContainer,
    onSecondaryContainer = RadarOnSecondaryContainer,
    background = RadarBackground,
    onBackground = RadarTextPrimary,
    surface = RadarSurface,
    onSurface = RadarTextPrimary,
    surfaceVariant = RadarSurfaceVariant,
    onSurfaceVariant = RadarTextSecondary,
    outline = RadarOutline,
    error = StatusError,
    onError = RadarTextPrimary
)

@Composable
fun HalhaPlusRadarTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = RadarDarkColorScheme,
            typography = RadarTypography,
            content = content
        )
    }
}
