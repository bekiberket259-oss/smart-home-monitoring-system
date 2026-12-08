
package com.example.smarthome.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SmartHomeDarkColors = darkColorScheme(
    primary = Color(0xFF6C8CFF),
    onPrimary = Color(0xFFFFFFFF),

    secondary = Color(0xFF35D6C5),
    onSecondary = Color(0xFF061B1A),

    tertiary = Color(0xFFB18CFF),

    background = Color(0xFF0B1020),
    onBackground = Color(0xFFF5F7FF),

    surface = Color(0xFF111A2E),
    onSurface = Color(0xFFF5F7FF),

    surfaceVariant = Color(0xFF1B2740),
    onSurfaceVariant = Color(0xFFB7C3DA),

    error = Color(0xFFFF5C70),
    onError = Color.White
)

@Composable
fun SmartHomeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SmartHomeDarkColors,
        content = content
    )
}
