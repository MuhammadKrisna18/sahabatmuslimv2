package com.sahabatmuslim.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF2B2104),
    background = IvoryBackground,
    onBackground = Color(0xFF141D1A),
    surface = IvorySurface,
    onSurface = Color(0xFF141D1A),
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = Color(0xFF41504A)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = EmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = Color(0xFFBDF5E4),
    secondary = GoldLight,
    onSecondary = Color(0xFF2B2104),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = Color(0xFFFCEFC7),
    background = SlateBackgroundDark,
    onBackground = Color(0xFFE4ECE9),
    surface = SlateSurfaceDark,
    onSurface = Color(0xFFE4ECE9),
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFB3C3BD)
)

@Composable
fun SahabatMuslimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
