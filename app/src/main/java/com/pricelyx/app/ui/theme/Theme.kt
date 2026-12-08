package com.pricelyx.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val PricelyxLightColors = lightColorScheme(
    primary = Color(0xFF2B286E),          // Deep Indigo from #11 bag & wordmark
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAD5FF),
    onPrimaryContainer = Color(0xFF1A174D),
    secondary = Color(0xFF8B7FD9),        // Pastel Lavender-Violet ribbon
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE8FF),
    onSecondaryContainer = Color(0xFF2B286E),
    tertiary = Color(0xFF10B981),         // Emerald savings highlight
    background = Color(0xFFF6F5FF),       // Soft Lavender canvas
    onBackground = Color(0xFF1A174D),
    surface = Color(0xFFEAE8FF),          // Logo #11 surface tint
    onSurface = Color(0xFF1A174D),
    surfaceVariant = Color(0xFFE0DCFF),
    onSurfaceVariant = Color(0xFF4B4778),
    outline = Color(0xFFC4B5FD)
)

private val PricelyxDarkColors = darkColorScheme(
    primary = Color(0xFFC4B5FD),
    onPrimary = Color(0xFF1A174D),
    primaryContainer = Color(0xFF2B286E),
    onPrimaryContainer = Color(0xFFEAE8FF),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF13112B),
    tertiary = Color(0xFF34D399),
    background = Color(0xFF110F29),
    onBackground = Color(0xFFF3F1FF),
    surface = Color(0xFF1B1840),
    onSurface = Color(0xFFF3F1FF),
    surfaceVariant = Color(0xFF262254),
    onSurfaceVariant = Color(0xFFC4B5FD),
    outline = Color(0xFF4C468C)
)

@Composable
fun PricelyxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PricelyxDarkColors
        else -> PricelyxLightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
