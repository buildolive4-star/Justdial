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
    primary = CobaltPrimary,
    onPrimary = CrispWhite,
    primaryContainer = CobaltSoft,
    onPrimaryContainer = CobaltDark,
    secondary = NavyDeep,
    onSecondary = CrispWhite,
    secondaryContainer = SlateLight,
    onSecondaryContainer = NavyDeep,
    tertiary = AmberAccent,
    onTertiary = NavyDeep,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = AmberDark,
    background = SnowBackground,
    onBackground = NavyDeep,
    surface = CrispWhite,
    onSurface = NavyDeep,
    surfaceVariant = SlateLight,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    error = RoseDanger,
    onError = CrispWhite,
    errorContainer = RoseSoft,
    onErrorContainer = RoseDark
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = NavyDeep,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF94A3B8),
    onSecondary = NavyDeep,
    secondaryContainer = NavySurface,
    onSecondaryContainer = CrispWhite,
    tertiary = AmberAccent,
    onTertiary = NavyDeep,
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = NavySurface,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    error = RoseDanger,
    onError = CrispWhite
)

private val LocalHubShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LocalHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LocalHubShapes,
        content = content
    )
}
