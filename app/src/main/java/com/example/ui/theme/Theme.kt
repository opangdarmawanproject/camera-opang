package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CineLensDarkColorScheme = darkColorScheme(
    primary = CinemaGold,
    onPrimary = CinemaOnGold,
    primaryContainer = CinemaGoldContainer,
    onPrimaryContainer = CinemaGold,
    secondary = CinemaCyan,
    onSecondary = CinemaObsidian,
    secondaryContainer = CinemaSurfaceBright,
    onSecondaryContainer = CinemaTungsten,
    tertiary = CinemaCrimson,
    onTertiary = CinemaTungsten,
    tertiaryContainer = CinemaCrimsonContainer,
    onTertiaryContainer = CinemaTungsten,
    background = CinemaObsidian,
    onBackground = CinemaTungsten,
    surface = CinemaSurface,
    onSurface = CinemaTungsten,
    surfaceVariant = CinemaSurfaceVariant,
    onSurfaceVariant = CinemaSilver,
    surfaceContainerLowest = CinemaObsidian,
    surfaceContainerLow = CinemaSurface,
    surfaceContainer = CinemaSurfaceVariant,
    surfaceContainerHigh = CinemaSurfaceBright,
    outline = CinemaOutline,
    outlineVariant = CinemaOutlineSubtle
)

val CineLensShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CineLensTheme(
    content: @Composable () -> Unit
) {
    // Pro camera interfaces are intentionally obsidian-dark to keep color grading
    // and viewfinder exposure perception completely accurate under any ambient lighting.
    MaterialTheme(
        colorScheme = CineLensDarkColorScheme,
        typography = Typography,
        shapes = CineLensShapes,
        content = content
    )
}
