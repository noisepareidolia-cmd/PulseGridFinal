package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperRuleLine
import com.example.ui.theme.PaperSurface

/**
 * Draws faint horizontal notebook paper ruling lines behind the screen.
 */
fun Modifier.notebookPaperLines(): Modifier = this.drawBehind {
    val stepPx = 28.dp.toPx()
    var y = stepPx
    while (y < size.height) {
        drawLine(
            color = PaperRuleLine,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
        y += stepPx
    }
}

/**
 * Draws diagonal pen-hatch pattern like secondary buttons and active blocks in PulseGrid.
 */
fun Modifier.inkHatchFill(
    lineColor: Color = InkBlack.copy(alpha = 0.08f),
    spacingDp: Dp = 6.dp
): Modifier = this.drawBehind {
    val step = spacingDp.toPx()
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(
            color = lineColor,
            start = Offset(x, size.height),
            end = Offset(x + size.height, 0f),
            strokeWidth = 1.dp.toPx()
        )
        x += step
    }
}

/**
 * Hand-sketched bordered panel with crisp ink outline and subtle offset sketch shadow.
 */
@Composable
fun InkPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = PaperSurface,
    hatched: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = modifier
            .drawBehind {
                // Subtle offset sketch double-line shadow on bottom & right
                val offset = 2.dp.toPx()
                drawLine(
                    color = InkBlack,
                    start = Offset(offset, size.height + offset),
                    end = Offset(size.width + offset, size.height + offset),
                    strokeWidth = 1.6.dp.toPx()
                )
                drawLine(
                    color = InkBlack,
                    start = Offset(size.width + offset, offset),
                    end = Offset(size.width + offset, size.height + offset),
                    strokeWidth = 1.6.dp.toPx()
                )
            }
            .clip(shape)
            .background(backgroundColor)
            .then(if (hatched) Modifier.inkHatchFill() else Modifier)
            .border(1.6.dp, InkBlack, shape),
        content = content
    )
}

@Composable
fun InkActionButton(
    onClick: () -> Unit,
    filled: Boolean,
    hatched: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(3.dp)
    val bg = if (filled) InkBlack else PaperSurface
    Surface(
        shape = shape,
        color = bg,
        contentColor = if (filled) PaperSurface else InkBlack,
        border = BorderStroke(1.6.dp, InkBlack),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 46.dp)
            .clip(shape)
            .then(if (!filled && hatched) Modifier.inkHatchFill(InkBlack.copy(alpha = 0.09f), 5.dp) else Modifier)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun InkToggleButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(3.dp)
    Surface(
        shape = shape,
        color = if (selected) InkBlack else PaperSurface,
        contentColor = if (selected) PaperSurface else InkBlack,
        border = BorderStroke(1.4.dp, InkBlack),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun LanguageTogglePill(
    language: com.example.model.AppLanguage,
    onSelectLanguage: (com.example.model.AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(3.dp)
    Row(
        modifier = modifier
            .border(1.3.dp, InkBlack, shape)
            .clip(shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        com.example.model.AppLanguage.entries.forEach { lang ->
            val selected = lang == language
            Box(
                modifier = Modifier
                    .background(if (selected) InkBlack else PaperSurface)
                    .clickable { onSelectLanguage(lang) }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Text(
                    text = lang.code,
                    fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp),
                    lineHeight = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp),
                    color = if (selected) PaperSurface else InkBlack
                )
            }
        }
    }
}
