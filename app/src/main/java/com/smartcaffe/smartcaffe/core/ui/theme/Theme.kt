package com.smartcaffe.smartcaffe.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SmartCafeColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = NavyPrimary,
    background = CafeBackground,
    error = CafeError
)

@Composable
fun SmartCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartCafeColorScheme,
        typography = SmartCafeTypography,
        shapes = SmartCafeShapes,
        content = content
    )
}