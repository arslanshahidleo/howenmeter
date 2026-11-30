package com.nordcab.meter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MeterColors = lightColorScheme(
    primary = NordCabRed,
    onPrimary = Color.White,
    background = MeterBackground,
    onBackground = MeterInk,
    surface = Color.White,
    onSurface = MeterInk,
)

@Composable
fun MeterAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MeterColors, typography = Typography, content = content)
}
