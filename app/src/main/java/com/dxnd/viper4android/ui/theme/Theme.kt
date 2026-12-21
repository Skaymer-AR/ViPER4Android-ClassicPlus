package com.dxnd.viper4android.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
    lightColorScheme(
        primary = md_theme_light_primary,
        onPrimary = md_theme_light_onPrimary,
        primaryContainer = md_theme_light_primaryContainer,
        onPrimaryContainer = md_theme_light_onPrimaryContainer,
        secondary = md_theme_light_secondary,
        onSecondary = md_theme_light_onSecondary,
        secondaryContainer = md_theme_light_secondaryContainer,
        onSecondaryContainer = md_theme_light_onSecondaryContainer,
        tertiary = md_theme_light_tertiary,
        onTertiary = md_theme_light_onTertiary,
        tertiaryContainer = md_theme_light_tertiaryContainer,
        onTertiaryContainer = md_theme_light_onTertiaryContainer,
        error = md_theme_light_error,
        onError = md_theme_light_onError,
        errorContainer = md_theme_light_errorContainer,
        onErrorContainer = md_theme_light_onErrorContainer,
        background = md_theme_light_background,
        onBackground = md_theme_light_onBackground,
        surface = md_theme_light_surface,
        onSurface = md_theme_light_onSurface,
        surfaceVariant = md_theme_light_surfaceVariant,
        onSurfaceVariant = md_theme_light_onSurfaceVariant,
        outline = md_theme_light_outline,
        outlineVariant = md_theme_light_outlineVariant,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF43D98B),
        onPrimary = Color(0xFF00391D),
        primaryContainer = Color(0xFF07532E),
        onPrimaryContainer = Color(0xFFB5F2CC),
        secondary = Color(0xFF8AD6A5),
        onSecondary = Color(0xFF07391F),
        secondaryContainer = Color(0xFF244D35),
        onSecondaryContainer = Color(0xFFC5F0D2),
        tertiary = Color(0xFFB3D8C2),
        onTertiary = Color(0xFF183B27),
        tertiaryContainer = Color(0xFF2D4D38),
        onTertiaryContainer = Color(0xFFD0EBD7),
        error = md_theme_dark_error,
        onError = md_theme_dark_onError,
        errorContainer = md_theme_dark_errorContainer,
        onErrorContainer = md_theme_dark_onErrorContainer,
        background = Color(0xFF0E1110),
        onBackground = Color(0xFFE1E8E2),
        surface = Color(0xFF0E1110),
        onSurface = Color(0xFFE1E8E2),
        surfaceVariant = Color(0xFF202723),
        onSurfaceVariant = Color(0xFFB5C0B7),
        outline = Color(0xFF7D8C81),
        outlineVariant = Color(0xFF3E4A42),
        surfaceContainerLow = Color(0xFF151B17),
        surfaceContainer = Color(0xFF1A211C),
        surfaceContainerHigh = Color(0xFF202923),
    )

@Composable
fun ViperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> {
                DarkColorScheme
            }

            else -> {
                LightColorScheme
            }
        }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
