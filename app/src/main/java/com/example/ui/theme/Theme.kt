package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CampusDarkColorScheme = darkColorScheme(
    primary = StudyIndigo,
    onPrimary = Color.White,
    primaryContainer = StudyIndigoDeep,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = StudyCyan,
    onSecondary = ObsidianBase,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = FeedViolet,
    onTertiary = Color.White,
    tertiaryContainer = FeedVioletDeep,
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = ObsidianElevated,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle,
    outlineVariant = GlassBorderSpecular,
    error = DangerCrimson,
    onError = Color.White
)

private val CampusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CampusPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CampusDarkColorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content
    )
}
