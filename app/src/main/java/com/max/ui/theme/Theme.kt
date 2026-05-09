package com.max.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark theme colors
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6E4EEE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A3EDB),
    onPrimaryContainer = Color(0xFFE8DBFF),
    secondary = Color(0xFF9D82F3),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF8B70E0),
    onSecondaryContainer = Color(0xFFF3EFFF),
    tertiary = Color(0xFF4A9FD8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2D7EBF),
    onTertiaryContainer = Color(0xFFDEF0FF),
    error = Color(0xFFFF6B5B),
    onError = Color.White,
    errorContainer = Color(0xFFCC3333),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F0F1E),
    onBackground = Color(0xFFE8E8F0),
    surface = Color(0xFF1A1A2E),
    onSurface = Color(0xFFE8E8F0),
    surfaceVariant = Color(0xFF2A2A3E),
    onSurfaceVariant = Color(0xFFC8C8D8),
    outline = Color(0xFF8A8A9A),
    outlineVariant = Color(0xFF4A4A5A)
)

// Light theme colors (optional)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6E4EEE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8DBFF),
    onPrimaryContainer = Color(0xFF2A0084),
    secondary = Color(0xFF9D82F3),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3EFFF),
    onSecondaryContainer = Color(0xFF3D2B7F),
    tertiary = Color(0xFF4A9FD8),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDEF0FF),
    onTertiaryContainer = Color(0xFF00457A),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFEFEFF),
    onBackground = Color(0xFF1A1A1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1A1A1F),
    surfaceVariant = Color(0xFFEBE1EB),
    onSurfaceVariant = Color(0xFF4A464F),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC7D0)
)

@Composable
fun MaxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaxTypography(),
        content = content
    )
}

@Composable
fun MaxTypography() = androidx.compose.material3.Typography()
