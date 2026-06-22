package com.example.fxconverter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// A small Revolut-ish palette. In a real app you'd flesh this out, but this is
// enough to see how MaterialTheme injects colours into the whole UI tree.
private val Indigo = Color(0xFF2E2A6B)
private val Electric = Color(0xFF6C5CE7)
private val Mint = Color(0xFF00D1B2)

private val LightColors = lightColorScheme(
    primary = Electric,
    secondary = Mint,
    background = Color(0xFFF7F7FB)
)

private val DarkColors = darkColorScheme(
    primary = Electric,
    secondary = Mint,
    background = Indigo
)

@Composable
fun FxConverterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
