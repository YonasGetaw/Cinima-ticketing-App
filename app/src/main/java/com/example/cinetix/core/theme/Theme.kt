package com.example.cinetix.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class CineTixExtendedColors(
    val surfaceSecondary: Color,
    val border: Color,
    val onSurfaceMuted: Color,
    val goldPrimary: Color,
    val goldSecondary: Color,
    val success: Color,
    val error: Color
)

val LocalCineTixExtendedColors = staticCompositionLocalOf {
    CineTixExtendedColors(
        surfaceSecondary = DarkSurfaceSecondary,
        border = DarkBorder,
        onSurfaceMuted = DarkOnSurfaceMuted,
        goldPrimary = DarkPrimary,
        goldSecondary = DarkSecondary,
        success = DarkSuccess,
        error = DarkError
    )
}

val LocalAppLanguage = staticCompositionLocalOf {
    AppLanguage.ENGLISH
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkBackground,
    secondary = DarkSecondary,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceSecondary,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkBorder,
    error = DarkError
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightBackground,
    secondary = LightSecondary,
    onSecondary = LightBackground,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceSecondary,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightBorder,
    error = LightError
)

enum class AppThemeMode {
    SYSTEM, DARK, LIGHT
}

enum class AppLanguage {
    ENGLISH, AMHARIC
}

@Composable
fun CineTixTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val extendedColors = if (darkTheme) {
        CineTixExtendedColors(
            surfaceSecondary = DarkSurfaceSecondary,
            border = DarkBorder,
            onSurfaceMuted = DarkOnSurfaceMuted,
            goldPrimary = DarkPrimary,
            goldSecondary = DarkSecondary,
            success = DarkSuccess,
            error = DarkError
        )
    } else {
        CineTixExtendedColors(
            surfaceSecondary = LightSurfaceSecondary,
            border = LightBorder,
            onSurfaceMuted = LightOnSurfaceMuted,
            goldPrimary = LightPrimary,
            goldSecondary = LightSecondary,
            success = LightSuccess,
            error = LightError
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            activity?.window?.let { window ->
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalCineTixExtendedColors provides extendedColors,
        LocalAppLanguage provides language
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

val MaterialTheme.extendedColors: CineTixExtendedColors
    @Composable
    get() = LocalCineTixExtendedColors.current
