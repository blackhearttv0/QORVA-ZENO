package com.qorva.zeno.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ZenoDarkColors = darkColorScheme(
    primary = ElectricBlue,
    secondary = VioletAccent,
    background = NavyBackground,
    surface = NavySurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun QorvaZenoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZenoDarkColors,
        typography = ZenoTypography,
        content = content
    )
}
