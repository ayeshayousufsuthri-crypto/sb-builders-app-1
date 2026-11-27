package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9EC3E6),
    onPrimary = SlateNavyDark,
    primaryContainer = SlateNavy,
    onPrimaryContainer = Color(0xFFE6F0FA),
    secondary = CopperAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF5A2F18),
    onSecondaryContainer = CopperSoft,
    tertiary = Color(0xFFD6B99A),
    background = DeepSteelBg,
    onBackground = Color(0xFFF1F4F8),
    surface = DeepSteelSurface,
    onSurface = Color(0xFFF1F4F8),
    surfaceVariant = DeepSteelVariant,
    onSurfaceVariant = Color(0xFFB5C1CE),
    outline = Color(0xFF394B5F)
)

private val LightColorScheme = lightColorScheme(
    primary = SlateNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7F2),
    onPrimaryContainer = SlateNavyDark,
    secondary = CopperAccent,
    onSecondary = Color.White,
    secondaryContainer = CopperSoft,
    onSecondaryContainer = CopperDark,
    tertiary = Color(0xFF7A5230),
    background = LimestoneBg,
    onBackground = InkPrimary,
    surface = LimestoneSurface,
    onSurface = InkPrimary,
    surfaceVariant = LimestoneVariant,
    onSurfaceVariant = InkSecondary,
    outline = LimestoneOutline
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SbBuildersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
