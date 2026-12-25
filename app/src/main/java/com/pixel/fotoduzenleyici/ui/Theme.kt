package com.pixel.fotoduzenleyici.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0B0B0F)
val Surface1 = Color(0xFF14141A)
val Surface2 = Color(0xFF1C1C24)
val StrokeC = Color(0xFF2A2A35)
val Accent = Color(0xFF6FE3C4)
val TextMain = Color(0xFFEDEDF2)
val TextDim = Color(0xFF9A9AA8)
val Danger = Color(0xFFFF6B6B)

private val Scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF04120E),
    secondary = Color(0xFF2E6F5E),
    background = Bg,
    onBackground = TextMain,
    surface = Surface1,
    onSurface = TextMain,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextDim,
    outline = StrokeC,
    error = Danger
)

@Composable
fun PixelTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
