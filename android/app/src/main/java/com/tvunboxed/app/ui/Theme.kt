package com.tvunboxed.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/* TVunboxed "Mixtape" tokens. Values mirror design/demo2.html and DESIGN.md.
   Radius is always zero; borders are 2px ink; shadows are flat offsets. */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD5CDFF),          // purple shell = primary action
    onPrimary = Color(0xFF2A1159),
    secondary = Color(0xFFC5E17A),        // neon green
    onSecondary = Color(0xFF3F4E00),
    tertiary = Color(0xFFADDBFF),         // electric blue
    onTertiary = Color(0xFF003454),
    background = Color(0xFF0E0F1A),
    onBackground = Color(0xFFEDEFFC),
    surface = Color(0xFF16182B),
    onSurface = Color(0xFFEDEFFC),
    surfaceVariant = Color(0xFF1F2238),
    onSurfaceVariant = Color(0xFFA6ACD6),
    error = Color(0xFFFFC3C3),
    onError = Color(0xFF880023),
    outline = Color(0xFF636889),
    outlineVariant = Color(0xFF2C3048),
    scrim = Color(0x9905060C)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2D241B),          // charcoal on periwinkle — classic Y2K
    onPrimary = Color(0xFFCCCFFA),
    secondary = Color(0xFF476000),
    onSecondary = Color(0xFFC5E17A),
    tertiary = Color(0xFF0B5A8F),
    onTertiary = Color(0xFFADDBFF),
    background = Color(0xFFCCCFFA),
    onBackground = Color(0xFF2D241B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2D241B),
    surfaceVariant = Color(0xFFF1ECE6),
    onSurfaceVariant = Color(0xFF5A5146),
    error = Color(0xFFA3002F),
    onError = Color(0xFFFFC3C3),
    outline = Color(0xFF2D241B),
    outlineVariant = Color(0xFFDCD3C6),
    scrim = Color(0x99CCCFFA)
)

private val SquareShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp)
)

@Composable
fun TVunboxedTheme(dark: Boolean? = null, content: @Composable () -> Unit) {
    val useDark = dark ?: isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        typography = Typography(),
        shapes = SquareShapes,
        content = content
    )
}
