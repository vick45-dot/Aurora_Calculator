package com.example.aurora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Aurora palette
val Ink          = Color(0xFF0B0E14)   // deep background
val InkRaised    = Color(0xFF141925)   // raised surface
val Glass        = Color(0xFF1C2333)   // key surface
val GlassLight   = Color(0xFF273043)   // key surface hover/light
val Mist         = Color(0xFF8A93A6)   // secondary text
val Snow         = Color(0xFFF2F5FA)   // primary text

val Aurora1      = Color(0xFF5EEAD4)   // teal
val Aurora2      = Color(0xFF7C9CFF)   // periwinkle
val Aurora3      = Color(0xFFB68CFF)   // violet
val Accent       = Color(0xFF7C9CFF)
val AccentSoft   = Color(0xFF2A3350)
val Danger       = Color(0xFFFF8FA3)

private val AuroraColors = darkColorScheme(
    background = Ink,
    surface = InkRaised,
    primary = Accent,
    onPrimary = Snow,
    onBackground = Snow,
    onSurface = Snow,
)

@Composable
fun AuroraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AuroraColors, content = content)
}
