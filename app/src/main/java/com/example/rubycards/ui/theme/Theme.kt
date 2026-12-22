package com.example.rubycards.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Фиксированная палитра: цвет приложения не зависит от обоев Android.
private val RubyColorScheme = lightColorScheme(
    primary = RubyRed,
    onPrimary = Color.White,
    primaryContainer = RubySoft,
    onPrimaryContainer = RubyDeep,
    secondary = RubyDeep,
    background = RubyBackground,
    onBackground = RubyInk,
    surface = Color.White,
    onSurface = RubyInk,
    onSurfaceVariant = RubyMuted,
    outline = RubyBorder,
    error = RubyRed
)

@Composable
fun RubyCardsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RubyColorScheme,
        typography = Typography,
        content = content
    )
}
