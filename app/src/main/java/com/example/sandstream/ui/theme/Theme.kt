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
    primaryContainer = Color(0xFFDCE7ED),
    onPrimaryContainer = SandNavyDeep,
    secondary = SandOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE7D7),
    onSecondaryContainer = Color(0xFF6D3210),
    tertiary = SandSteel,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = Error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9BBBCB),
    onPrimary = SandNavyDeep,
    primaryContainer = Color(0xFF29475B),
    onPrimaryContainer = Color(0xFFE0EDF3),
    secondary = SandOrangeLight,
    onSecondary = Color(0xFF291507),
    secondaryContainer = Color(0xFF633719),
    onSecondaryContainer = Color(0xFFFFE2CF),
    tertiary = Color(0xFFB0BEC6),
    onTertiary = Color(0xFF20313B),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val SandStreamShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
