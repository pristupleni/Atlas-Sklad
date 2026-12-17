package com.atlassklad.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light Colors (Atlas Sklad - Rich Navy & Modern Emerald accents)
private val LightPrimary = Color(0xFF1E3A8A) // Navy Blue
private val LightOnPrimary = Color.White
private val LightPrimaryContainer = Color(0xFFDBEAFE)
private val LightOnPrimaryContainer = Color(0xFF1E40AF)

private val LightSecondary = Color(0xFF0D9488) // Teal / Emerald
private val LightOnSecondary = Color.White
private val LightSecondaryContainer = Color(0xFFCCFBF1)
private val LightOnSecondaryContainer = Color(0xFF115E59)

private val LightBackground = Color(0xFFF8FAFC)
private val LightOnBackground = Color(0xFF0F172A)
private val LightSurface = Color.White
private val LightOnSurface = Color(0xFF0F172A)

// Dark Colors
private val DarkPrimary = Color(0xFF60A5FA)
private val DarkOnPrimary = Color(0xFF0F172A)
private val DarkPrimaryContainer = Color(0xFF1E3A8A)
private val DarkOnPrimaryContainer = Color(0xFFBFDBFE)

private val DarkSecondary = Color(0xFF2DD4BF)
private val DarkOnSecondary = Color(0xFF0F172A)
private val DarkSecondaryContainer = Color(0xFF115E59)
private val DarkOnSecondaryContainer = Color(0xFF99F6E4)

private val DarkBackground = Color(0xFF0F172A)
private val DarkOnBackground = Color(0xFFF8FAFC)
private val DarkSurface = Color(0xFF1E293B)
private val DarkOnSurface = Color(0xFFF8FAFC)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface
)

@Composable
fun AtlasSkladTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
