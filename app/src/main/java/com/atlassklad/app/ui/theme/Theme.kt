package com.atlassklad.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==================== DESIGN TOKENS ====================

// Spacing
val SpacingXXS = 4.dp
val SpacingXS = 8.dp
val SpacingS = 12.dp
val SpacingM = 16.dp
val SpacingL = 20.dp
val SpacingXL = 24.dp
val SpacingXXL = 32.dp

// Border Radius
val RadiusS = 8.dp
val RadiusM = 12.dp
val RadiusL = 16.dp
val RadiusFull = CircleShape

// ==================== LIGHT COLORS ====================

private val LightPrimary = Color(0xFF1E3A8A) // Navy Blue
private val LightOnPrimary = Color.White
private val LightPrimaryContainer = Color(0xFFDBEAFE)
private val LightOnPrimaryContainer = Color(0xFF1E40AF)

private val LightSecondary = Color(0xFF0D9488) // Teal / Emerald
private val LightOnSecondary = Color.White
private val LightSecondaryContainer = Color(0xFFCCFBF1)
private val LightOnSecondaryContainer = Color(0xFF115E59)

private val LightTertiary = Color(0xFF7C3AED) // Violet accent
private val LightOnTertiary = Color.White
private val LightTertiaryContainer = Color(0xFFEDE9FE)
private val LightOnTertiaryContainer = Color(0xFF6D28D9)

private val LightBackground = Color(0xFFF8FAFC)
private val LightOnBackground = Color(0xFF0F172A)
private val LightSurface = Color.White
private val LightOnSurface = Color(0xFF0F172A)
private val LightSurfaceVariant = Color(0xFFF1F5F9)
private val LightOnSurfaceVariant = Color(0xFF475569)
private val LightOutline = Color(0xFFCBD5E1)

private val LightError = Color(0xFFDC2626)
private val LightOnError = Color.White
private val LightErrorContainer = Color(0xFFFEE2E2)
private val LightOnErrorContainer = Color(0xFFB91C1C)

// ==================== DARK COLORS ====================

private val DarkPrimary = Color(0xFF60A5FA)
private val DarkOnPrimary = Color(0xFF0F172A)
private val DarkPrimaryContainer = Color(0xFF1E3A8A)
private val DarkOnPrimaryContainer = Color(0xFFBFDBFE)

private val DarkSecondary = Color(0xFF2DD4BF)
private val DarkOnSecondary = Color(0xFF0F172A)
private val DarkSecondaryContainer = Color(0xFF115E59)
private val DarkOnSecondaryContainer = Color(0xFF99F6E4)

private val DarkTertiary = Color(0xFFA78BFA)
private val DarkOnTertiary = Color(0xFF312E81)
private val DarkTertiaryContainer = Color(0xFF5B21B6)
private val DarkOnTertiaryContainer = Color(0xFFEDE9FE)

private val DarkBackground = Color(0xFF0F172A)
private val DarkOnBackground = Color(0xFFF8FAFC)
private val DarkSurface = Color(0xFF1E293B)
private val DarkOnSurface = Color(0xFFF8FAFC)
private val DarkSurfaceVariant = Color(0xFF334155)
private val DarkOnSurfaceVariant = Color(0xFF94A3B8)
private val DarkOutline = Color(0xFF334155)

private val DarkError = Color(0xFFF87171)
private val DarkOnError = Color(0xFF0F172A)
private val DarkErrorContainer = Color(0xFF7F1D1D)
private val DarkOnErrorContainer = Color(0xFFFEE2E2)

// ==================== TYPOGRAPHY ====================

private val AtlasFontFamily = FontFamily.Default

private val AtlasTypography = Typography(
    displayLarge = TextStyle(fontFamily = AtlasFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
    displayMedium = TextStyle(fontFamily = AtlasFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    displaySmall = TextStyle(fontFamily = AtlasFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = AtlasFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    headlineMedium = TextStyle(fontFamily = AtlasFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    headlineSmall = TextStyle(fontFamily = AtlasFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleLarge = TextStyle(fontFamily = AtlasFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = AtlasFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = AtlasFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = AtlasFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = AtlasFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = AtlasFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = AtlasFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = AtlasFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = AtlasFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
)

// ==================== COLOR SCHEMES ====================

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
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
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

// ==================== THEME ====================

@Composable
fun AtlasSkladTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtlasTypography,
        content = content
    )
}

// ==================== HELPER EXTENSIONS ====================

fun Color.withAlpha(alpha: Float) = copy(alpha = alpha)
