package com.example.sandstream.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SandNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2EBF0),
    onPrimaryContainer = SandNavy,
    secondary = SandOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE8DA),
    onSecondaryContainer = Color(0xFF6B3512),
    tertiary = Color(0xFF637985),
    onTertiary = Color.White,
    background = SandBackground,
    onBackground = SandText,
    surface = SandSurface,
    onSurface = SandText,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = SandTextSecondary,
    outline = SandOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFAAC5D4),
    onPrimary = Color(0xFF102B3B),
    primaryContainer = Color(0xFF294858),
    onPrimaryContainer = Color(0xFFDCEAF1),
    secondary = Color(0xFFFFAB70),
    onSecondary = Color(0xFF48220B),
    secondaryContainer = Color(0xFF633719),
    onSecondaryContainer = Color(0xFFFFDCC5),
    tertiary = Color(0xFFB4C8D1),
    onTertiary = Color(0xFF243943),
    background = Color(0xFF101A20),
    onBackground = Color(0xFFE6EDF1),
    surface = Color(0xFF18262F),
    onSurface = Color(0xFFE6EDF1),
    surfaceVariant = Color(0xFF263943),
    onSurfaceVariant = Color(0xFFC0CDD4),
    outline = Color(0xFF40535E)
)

private val SandStreamShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SandStreamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = SandStreamShapes,
        content = content
    )
}
