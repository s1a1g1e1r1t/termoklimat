package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ThermalSemanticColors(
    val indoorAccent: Color,
    val indoorContainer: Color,
    val outdoorAccent: Color,
    val outdoorContainer: Color,
    val comfortAccent: Color,
    val alertAccent: Color,
    val cardBorder: Color
)

val LocalThermalColors = staticCompositionLocalOf {
    ThermalSemanticColors(
        indoorAccent = ThermalAmber,
        indoorContainer = ThermalAmberContainerLight,
        outdoorAccent = GlacialCyan,
        outdoorContainer = GlacialCyanContainerLight,
        comfortAccent = ComfortEmerald,
        alertAccent = AlertRose,
        cardBorder = OutlineLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = GlacialCyan,
    onPrimary = Color.White,
    primaryContainer = GlacialCyanContainerLight,
    onPrimaryContainer = InkPrimaryLight,
    secondary = ThermalAmber,
    onSecondary = Color.White,
    secondaryContainer = ThermalAmberContainerLight,
    onSecondaryContainer = InkPrimaryLight,
    tertiary = ComfortEmerald,
    background = SlateBgLight,
    onBackground = InkPrimaryLight,
    surface = SlateSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SlateSurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineLight,
    error = AlertRose
)

private val DarkColorScheme = darkColorScheme(
    primary = GlacialCyanLight,
    onPrimary = ObsidianBgDark,
    primaryContainer = GlacialCyanContainerDark,
    onPrimaryContainer = InkPrimaryDark,
    secondary = ThermalAmberLight,
    onSecondary = ObsidianBgDark,
    secondaryContainer = ThermalAmberContainerDark,
    onSecondaryContainer = InkPrimaryDark,
    tertiary = ComfortEmeraldLight,
    background = ObsidianBgDark,
    onBackground = InkPrimaryDark,
    surface = ObsidianSurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariantDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = OutlineDark,
    error = AlertRoseLight
)

val ThermoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun ThermoKlimatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val thermalColors = if (darkTheme) {
        ThermalSemanticColors(
            indoorAccent = ThermalAmberLight,
            indoorContainer = ThermalAmberContainerDark,
            outdoorAccent = GlacialCyanLight,
            outdoorContainer = GlacialCyanContainerDark,
            comfortAccent = ComfortEmeraldLight,
            alertAccent = AlertRoseLight,
            cardBorder = OutlineDark
        )
    } else {
        ThermalSemanticColors(
            indoorAccent = ThermalAmber,
            indoorContainer = ThermalAmberContainerLight,
            outdoorAccent = GlacialCyan,
            outdoorContainer = GlacialCyanContainerLight,
            comfortAccent = ComfortEmerald,
            alertAccent = AlertRose,
            cardBorder = OutlineLight
        )
    }

    CompositionLocalProvider(LocalThermalColors provides thermalColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ThermoTypography,
            shapes = ThermoShapes,
            content = content
        )
    }
}
