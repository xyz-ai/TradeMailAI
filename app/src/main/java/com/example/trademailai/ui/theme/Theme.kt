package com.example.trademailai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Teal500,
    secondary = Slate200,
    background = Navy900,
    surface = Navy700,
    onPrimary = White,
    onSecondary = White,
    onBackground = White,
    onSurface = White
)

private val LightColorScheme = lightColorScheme(
    primary = Navy700,
    secondary = Teal500,
    background = Slate100,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onBackground = Navy900,
    onSurface = Navy900
)

@Composable
fun TradeMailAITheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
