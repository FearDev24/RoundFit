package com.roundfit.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RoundFitColors = darkColorScheme(
    primary = Color(0xFFB6F36A),
    onPrimary = Color(0xFF1E2A0B),
    secondary = Color(0xFFFFB86B),
    tertiary = Color(0xFF86D9FF),
    background = Color(0xFF0B0D12),
    surface = Color(0xFF151922),
    surfaceVariant = Color(0xFF222936),
    onSurface = Color(0xFFE8ECF2),
)

@Composable
fun RoundFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoundFitColors,
        content = content,
    )
}

