package com.shanshan.diary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Pink,
    onPrimary = Color.White,
    primaryContainer = PinkSoft,
    onPrimaryContainer = Cocoa,
    background = AppBackground,
    onBackground = Cocoa,
    surface = CardWhite,
    onSurface = Cocoa,
    surfaceVariant = PinkPale,
    onSurfaceVariant = CocoaSoft,
    outline = Border,
    error = Color(0xFFE54855),
)

@Composable
fun ShanshanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = ShanshanTypography,
        content = content,
    )
}
