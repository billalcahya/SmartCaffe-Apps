package com.smartcaffe.smartcaffe.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = CoffeePrimary,
    onPrimary = WarmSurface,
    primaryContainer = CoffeePrimary,
    onPrimaryContainer = WarmSurface,
    secondary = CoffeeAccent,
    onSecondary = WarmSurface,
    secondaryContainer = WarmSurfaceVariant,
    onSecondaryContainer = CharcoalTextPrimary,
    tertiary = CharcoalTextSecondary,
    tertiaryContainer = WarmSurfaceVariant,
    onTertiaryContainer = CharcoalTextPrimary,
    background = WarmBackground,
    onBackground = CharcoalTextPrimary,
    surface = WarmSurface,
    onSurface = CharcoalTextPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = CharcoalTextSecondary,
    outline = WarmBorder,
    outlineVariant = WarmBorder.copy(alpha = 0.6f),
    error = StatusOutOfStockText,
    onError = WarmSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = MonoDarkTextPrimary,
    onPrimary = MonoDarkBackground,
    primaryContainer = MonoDarkTextPrimary,
    onPrimaryContainer = MonoDarkBackground,
    secondary = CoffeeAccent,
    onSecondary = MonoDarkBackground,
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
    error = StatusOutOfStockText,
    onError = MonoDarkSurface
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