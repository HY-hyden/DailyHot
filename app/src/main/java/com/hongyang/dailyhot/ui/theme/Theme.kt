package com.hongyang.dailyhot.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = SignalRed,
    onPrimary = Color.White,
    secondary = Cobalt,
    tertiary = Amber,
    background = Paper,
    onBackground = Ink,
    surface = PaperBright,
    onSurface = Ink,
    surfaceVariant = NewsGray,
    onSurfaceVariant = InkSoft,
    outline = Line,
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = SignalRedDark,
    onPrimary = Color(0xFF2B0906),
    secondary = Color(0xFF75B6D4),
    tertiary = Color(0xFFE7B25B),
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightVariant,
    onSurfaceVariant = NightMuted,
    outline = NightLine,
    error = Color(0xFFFFB4AB)
)

@Composable
fun DailyHotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DailyHotTypography,
        content = content
    )
}