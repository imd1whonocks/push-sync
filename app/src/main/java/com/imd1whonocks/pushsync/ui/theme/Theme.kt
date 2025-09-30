package com.imd1whonocks.pushsync.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

// Light Theme Colors (often pastel/bright)
val LightPrimary = Color(0xFF6750A4)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFEADDFF)
// ... define other light colors (Secondary, Surface, Background, etc.)

// Dark Theme Colors (often deeper/muted)
val DarkPrimary = Color(0xFFD0BCFF)
val DarkOnPrimary = Color(0xFF381E72)
val DarkPrimaryContainer = Color(0xFF4F378B)
// ... define other dark colors (Secondary, Surface, Background, etc.)

// Fallback Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    // Add other colors here:
    secondary = Color(0xFF625b71),
    surface = Color(0xFFEADDFF),
    background = Color(0xFFFFFBFE),
    /* ... other M3 color roles */
)

// Fallback Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    // Add other colors here:
    secondary = Color(0xFFCCC2DC),
    surface = Color(0xFF1C1B1F),
    background = Color(0xFF1C1B1F),
    /* ... other M3 color roles */
)

@Composable
fun MyAppTheme(
    // 1. Check for system dark mode preference
    darkTheme: Boolean = isSystemInDarkTheme(),
    // 2. Enable Dynamic Color (Material You) for Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    // Logic to select the ColorScheme
    val colorScheme = when {
        // Use Dynamic Color if available (Android 12 / API 31+) and enabled
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Fallback to custom Dark Scheme
        darkTheme -> DarkColorScheme
        // Fallback to custom Light Scheme
        else -> LightColorScheme
    }

    // You would define AppTypography and AppShapes here or import them
    // For simplicity, we'll use MaterialTheme defaults or simple definitions

    // The core theming Composable
    MaterialTheme(
        colorScheme = colorScheme,
        typography = /* AppTypography */ MaterialTheme.typography, // Use default for now
        shapes = /* AppShapes */ MaterialTheme.shapes,           // Use default for now
        content = content
    )
}