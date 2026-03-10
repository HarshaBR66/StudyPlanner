package com.mindmatrix.studyplanner.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BlueAccent,
    secondary = OrangeAccent,
    tertiary = GreenAccent,
    background = Cloud,
    surface = ColorWhite,
    surfaceVariant = ColorMist,
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = SoftSlate
)

private val DarkColors = darkColorScheme(
    primary = BlueAccent,
    secondary = OrangeAccent,
    tertiary = GreenAccent,
    background = DeepSlate,
    surface = ColorNightSurface,
    surfaceVariant = ColorNightVariant,
    onBackground = Cloud,
    onSurface = Cloud,
    onSurfaceVariant = ColorNightText
)

@Composable
fun StudyPlannerTheme(
    useDarkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val darkTheme = useDarkTheme ?: isSystemInDarkTheme()
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }.copy(
        primary = BlueAccent,
        secondary = OrangeAccent,
        tertiary = GreenAccent
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
