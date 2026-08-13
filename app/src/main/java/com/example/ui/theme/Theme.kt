package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TealAccent,
    onPrimary = Color.White,
    primaryContainer = TealLightBg,
    onPrimaryContainer = NavyPrimary,
    secondary = PurpleContainer,
    onSecondary = TealDark,
    secondaryContainer = PurpleContainer,
    onSecondaryContainer = NavyPrimary,
    tertiary = NavyLight,
    background = SurfaceLight,
    onBackground = TealDark,
    surface = Color.White,
    onSurface = TealDark,
    surfaceVariant = Color(0xFFF3EDF7),
    onSurfaceVariant = Color(0xFF49454F),
    outline = CardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = PurpleFab,
    onPrimary = PurpleFabText,
    primaryContainer = NavyLight,
    onPrimaryContainer = Color.White,
    secondary = PurpleContainer,
    onSecondary = NavyPrimary,
    background = NavyPrimary,
    onBackground = Color.White,
    surface = NavyLight,
    onSurface = Color.White,
    surfaceVariant = NavyPrimary,
    onSurfaceVariant = Color(0xFFE8DEF8),
    outline = CardBorder
)

@Composable
fun CollegePortalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
