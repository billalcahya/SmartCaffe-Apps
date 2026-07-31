package com.smartcaffe.smartcaffe.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MonoBlack,
    onPrimary = MonoWhite,
    primaryContainer = MonoBlack,
    onPrimaryContainer = MonoWhite,
    secondary = MonoBlack,
    onSecondary = MonoWhite,
    secondaryContainer = MonoSurfaceVariantLight,
    onSecondaryContainer = MonoTextPrimaryLight,
    tertiary = MonoTextSecondaryLight,
    tertiaryContainer = MonoSurfaceVariantLight,
    onTertiaryContainer = MonoTextPrimaryLight,
    background = MonoOffWhite,
    onBackground = MonoTextPrimaryLight,
    surface = MonoWhite,
    onSurface = MonoTextPrimaryLight,
    surfaceVariant = MonoSurfaceVariantLight,
    onSurfaceVariant = MonoTextSecondaryLight,
    outline = MonoBorderLight,
    outlineVariant = MonoBorderLight.copy(alpha = 0.5f),
    error = MonoError,
    onError = MonoWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = MonoWhite,
    onPrimary = MonoBlack,
    primaryContainer = MonoWhite,
    onPrimaryContainer = MonoBlack,
    secondary = MonoWhite,
    onSecondary = MonoBlack,
    secondaryContainer = MonoDarkSurfaceVariant,
    onSecondaryContainer = MonoDarkTextPrimary,
    tertiary = MonoDarkTextSecondary,
    tertiaryContainer = MonoDarkSurfaceVariant,
    onTertiaryContainer = MonoDarkTextPrimary,
    background = MonoDarkBackground,
    onBackground = MonoDarkTextPrimary,
    surface = MonoDarkSurface,
    onSurface = MonoDarkTextPrimary,
    surfaceVariant = MonoDarkSurfaceVariant,
    onSurfaceVariant = MonoDarkTextSecondary,
    outline = MonoDarkBorder,
    outlineVariant = MonoDarkBorder.copy(alpha = 0.5f),
    error = MonoError,
    onError = MonoWhite
)

@Composable
fun SmartCafeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SmartCafeTypography,
        shapes = SmartCafeShapes,
        content = content
    )
}