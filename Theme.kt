package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NotebookInkColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PaperSurface,
    primaryContainer = InkBlack,
    onPrimaryContainer = PaperSurface,
    secondary = InkCharcoal,
    onSecondary = PaperSurface,
    secondaryContainer = PaperSurfaceContainer,
    onSecondaryContainer = InkBlack,
    tertiary = InkAccentRed,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDE8E5),
    onTertiaryContainer = InkAccentRed,
    background = PaperBackground,
    onBackground = InkBlack,
    surface = PaperSurface,
    onSurface = InkBlack,
    surfaceVariant = PaperSurfaceContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperSurfaceLow,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    outline = InkOutline,
    outlineVariant = InkOutlineSubtle
)

private val SketchShapes = Shapes(
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun GuitarModesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NotebookInkColorScheme,
        typography = Typography,
        shapes = SketchShapes,
        content = content
    )
}
