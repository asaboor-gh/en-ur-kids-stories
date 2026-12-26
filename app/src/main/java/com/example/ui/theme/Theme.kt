package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = QaidaTealPrimary,
    onPrimary = Color.White,
    primaryContainer = QaidaTealLight,
    onPrimaryContainer = QaidaTealDark,
    secondary = QaidaMarigoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = QaidaMarigoldContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = QaidaCoralTertiary,
    onTertiary = Color.White,
    tertiaryContainer = QaidaCoralContainer,
    onTertiaryContainer = Color(0xFF881337),
    background = QaidaCreamBg,
    onBackground = QaidaInkDark,
    surface = QaidaSurfaceLight,
    onSurface = QaidaInkDark,
    surfaceVariant = QaidaSurfaceWarm,
    onSurfaceVariant = QaidaInkMuted,
    outline = QaidaOutlineSoft
)

private val DarkColorScheme = darkColorScheme(
    primary = QaidaTealPrimaryDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF1D4E4B),
    onPrimaryContainer = QaidaTealLight,
    secondary = QaidaMarigoldDark,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF6B3B10),
    onSecondaryContainer = QaidaMarigoldContainer,
    tertiary = QaidaCoralDark,
    onTertiary = Color(0xFF4C0519),
    tertiaryContainer = Color(0xFF7A1C37),
    onTertiaryContainer = QaidaCoralContainer,
    background = QaidaDarkBg,
    onBackground = Color(0xFFF3F7F7),
    surface = QaidaDarkSurface,
    onSurface = Color(0xFFF3F7F7),
    surfaceVariant = QaidaDarkSurfaceAlt,
    onSurfaceVariant = Color(0xFFD5E1E2),
    outline = QaidaDarkOutline
)

val QaidaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun UrduQaidaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = QaidaTypography,
        shapes = QaidaShapes,
        content = content
    )
}
