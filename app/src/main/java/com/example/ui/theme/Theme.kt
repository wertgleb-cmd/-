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

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioVermilion,
    onPrimary = Color.White,
    primaryContainer = StudioVermilionContainerLight,
    onPrimaryContainer = Color(0xFF410E05),
    secondary = StudioCobalt,
    onSecondary = Color.White,
    secondaryContainer = StudioCobaltContainerLight,
    onSecondaryContainer = Color(0xFF0A1D52),
    tertiary = Color(0xFF1F7A5C),
    onTertiary = Color.White,
    background = StudioPaperBackground,
    onBackground = StudioInkPrimary,
    surface = StudioPaperSurface,
    onSurface = StudioInkPrimary,
    surfaceVariant = StudioPaperSurfaceVariant,
    onSurfaceVariant = StudioInkSecondary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = Color(0xFFF1EFE9),
    surfaceContainerHigh = Color(0xFFE9E6DF),
    surfaceContainerHighest = Color(0xFFE0DDD4),
    outline = StudioPaperOutline,
    outlineVariant = StudioPaperOutlineVariant,
)

private val StudioDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF6D54),
    onPrimary = Color(0xFF3E0B03),
    primaryContainer = StudioVermilionContainerDark,
    onPrimaryContainer = Color(0xFFFFDAD3),
    secondary = Color(0xFF7FA5FF),
    onSecondary = Color(0xFF0A205C),
    secondaryContainer = StudioCobaltContainerDark,
    onSecondaryContainer = Color(0xFFD6E2FF),
    tertiary = Color(0xFF5CD4A8),
    onTertiary = Color(0xFF003827),
    background = DarkroomBackground,
    onBackground = DarkroomInkPrimary,
    surface = DarkroomSurface,
    onSurface = DarkroomInkPrimary,
    surfaceVariant = DarkroomSurfaceVariant,
    onSurfaceVariant = DarkroomInkSecondary,
    surfaceContainerLowest = Color(0xFF0C0D10),
    surfaceContainerLow = Color(0xFF16171C),
    surfaceContainer = Color(0xFF1D1F25),
    surfaceContainerHigh = Color(0xFF25272F),
    surfaceContainerHighest = Color(0xFF2E313B),
    outline = DarkroomOutline,
    outlineVariant = DarkroomOutlineVariant,
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PantoneStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content,
    )
}
