package com.dola.mcandroidlauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7BD88F),
    onPrimary = Color(0xFF0B2A14),
    secondary = Color(0xFFE8C86A),
    background = Color(0xFF101410),
    surface = Color(0xFF182018),
    onBackground = Color(0xFFE8F2E8),
    onSurface = Color(0xFFE8F2E8)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    secondary = Color(0xFF8D6E00),
    background = Color(0xFFF4F8F2),
    surface = Color.White,
    onBackground = Color(0xFF172117),
    onSurface = Color(0xFF172117)
)

@Composable
fun MMCLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
