package com.example.lab52_contactapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = AppBlueDark,
    onPrimary = Color.White,
    secondary = AppBlue,
    error = DangerRed
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    secondary = AppBlue,
    error = Color(0xFFEF9A9A)
)

@Composable
fun Lab52ContactAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
