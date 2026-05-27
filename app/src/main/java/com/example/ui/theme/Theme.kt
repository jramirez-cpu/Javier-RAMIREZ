package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = BgDark,
    background = BgDark,
    onBackground = TextLight,
    surface = PanelDark,
    onSurface = TextLight,
    surfaceVariant = PanelSecondary,
    onSurfaceVariant = TextMuted,
    outline = BorderDark,
    secondary = NeonGreen,
    tertiary = MuscleEspaldaColor
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark-theme for Solo Leveling RPG vibe
    dynamicColor: Boolean = false, // Force custom dark palette to keep the gaming aesthetic cohesive
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
