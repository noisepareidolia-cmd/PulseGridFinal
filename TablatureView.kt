package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NoteName
import com.example.model.TabNote
import com.example.theory.TablatureGenerator
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOutlineSubtle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PaperSurfaceLow

@Composable
fun RootSelectorRow(
    selectedRoot: NoteName,
    onSelectRoot: (NoteName) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(NoteName.entries, key = { it.pitchClass }) { note ->
            val isSelected = note == selectedRoot
            Surface(
                shape = RoundedCornerShape(3.dp),
                color = if (isSelected) InkBlack else PaperSurface,
                contentColor = if (isSelected) PaperSurface else InkBlack,
                border = BorderStroke(1.5.dp, InkBlack),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(3.dp))
                    .clickable { onSelectRoot(note) }
                    .testTag("root_chip_${note.name}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = note.shortLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TablatureView(
    notes: List<TabNote>,
    activeStepIndex: Int?,
    showDegrees: Boolean,
    language: com.example.model.AppLanguage = com.example.model.AppLanguage.UA,
    dividerEvery: Int = 3,
    onNoteClick: (TabNote) -> Unit,
    onCopiedTab: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(activeStepIndex, notes) {
        if (activeStepIndex != null && notes.isNotEmpty()) {
            val pos = notes.indexOfFirst { it.stepIndex == activeStepIndex }
            if (pos >= 0) {
                val targetPx = (pos * 100 - 220).coerceAtLeast(0)
                scrollState.animateScrollTo(targetPx)
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Legend & Copy ASCII Tab Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Solid black legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(InkBlack, RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = com.example.ui.AppStrings.legendRoot(language),
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                // Hatched legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(PaperSurface, RoundedCornerShape(2.dp))
                            .inkHatchFill(InkBlack.copy(alpha = 0.35f), 3.dp)
                            .border(1.2.dp, InkBlack, RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = com.example.ui.AppStrings.legendChar(language),
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
            }

            IconButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(formatAsciiTab(notes)))
                    onCopiedTab?.invoke()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("copy_tab_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy tablature",
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Sketch Tab Grid Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.4.dp, InkBlack, RoundedCornerShape(3.dp))
                .background(PaperSurfaceLow, RoundedCornerShape(3.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val startX = 28.dp.toPx()
                        val headerH = 18.dp.toPx()
                        val rowH = 28.dp.toPx()
                        for (s in 0..5) {
                            val y = headerH + rowH * s + rowH / 2f
                            val strokeW = (0.9f + s * 0.22f).dp.toPx()
                            drawLine(
                                color = InkBlack.copy(alpha = 0.55f),
                                start = Offset(startX, y),
                                end = Offset(size.width - 4.dp.toPx(), y),
                                strokeWidth = strokeW
                            )
                        }
                    }
            ) {
                // Fixed String Labels (e, B, G, D, A, E)
                Column(
                    modifier = Modifier.width(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header spacer for beat numbers
                    Box(modifier = Modifier.height(18.dp))
                    TablatureGenerator.STRING_LABELS.forEach { label ->
                        Box(
                            modifier = Modifier.height(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkBlack
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.height(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showDegrees) {
                                com.example.ui.AppStrings.degShort(language)
                            } else {
                                com.example.ui.AppStrings.noteShort(language)
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = InkMuted
                        )
                    }
                }

                // Scrollable Grid Columns
                val columnWidth = if (notes.size <= 3) 48.dp else 34.dp
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState)
                ) {
                    Spacer(modifier = Modifier.width(4.dp))
                    notes.forEachIndexed { colIndex, tabNote ->
                        val isActive = activeStepIndex == tabNote.stepIndex
                        val showDivider = dividerEvery > 0 && colIndex > 0 && colIndex % dividerEvery == 0

                        Column(
                            modifier = Modifier
                                .width(columnWidth)
                                .background(
                                    if (isActive) InkAccentRed.copy(alpha = 0.12f) else Color.Transparent
                                )
                                .drawBehind {
                                    // Vertical light measure line every 3 notes (like PulseGrid grid slots)
                                    if (showDivider) {
                                        drawLine(
                                            color = InkOutlineSubtle.copy(alpha = 0.55f),
                                            start = Offset(0f, 18.dp.toPx()),
                                            end = Offset(0f, size.height - 18.dp.toPx()),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }
                                    // Draw 6 horizontal string lines across this column
                                    val headerH = 18.dp.toPx()
                                    val rowH = 28.dp.toPx()
                                    for (s in 0..5) {
                                        val y = headerH + rowH * s + rowH / 2f
                                        val strokeW = (0.9f + s * 0.22f).dp.toPx()
                                        drawLine(
                                            color = InkBlack.copy(alpha = 0.55f),
                                            start = Offset(0f, y),
                                            end = Offset(size.width, y),
                                            strokeWidth = strokeW
                                        )
                                    }
                                }
                                .clickable { onNoteClick(tabNote) }
                                .testTag("tab_note_${tabNote.stepIndex}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Step number header (1, 2, 3...)
                            Box(
                                modifier = Modifier.height(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${colIndex + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isActive) InkAccentRed else InkMuted
                                )
                            }

                            // 6 strings
                            for (s in 0..5) {
                                Box(
                                    modifier = Modifier.height(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (s == tabNote.stringIndex) {
                                        val cellShape = RoundedCornerShape(3.dp)
                                        val cellBg = when {
                                            isActive -> InkAccentRed
                                            tabNote.isRoot -> InkBlack
                                            else -> PaperSurface
                                        }
                                        val cellFg = when {
                                            isActive || tabNote.isRoot -> PaperSurface
                                            else -> InkBlack
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(width = 26.dp, height = 22.dp)
                                                .clip(cellShape)
                                                .background(cellBg)
                                                .then(
                                                    if (!isActive && !tabNote.isRoot && tabNote.isCharacteristic) {
                                                        Modifier.inkHatchFill(InkBlack.copy(alpha = 0.22f), 3.5.dp)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .border(
                                                    width = if (tabNote.isCharacteristic || isActive) 1.6.dp else 1.2.dp,
                                                    color = if (isActive) InkAccentRed else InkBlack,
                                                    shape = cellShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = tabNote.fret.toString(),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                color = cellFg,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier.height(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showDegrees) tabNote.degreeLabel else tabNote.noteName.shortLabel,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = if (tabNote.isRoot || isActive) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp,
                                    color = when {
                                        isActive -> InkAccentRed
                                        tabNote.isRoot -> InkBlack
                                        else -> InkMuted
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
        }
    }
}

fun formatAsciiTab(notes: List<TabNote>): String {
    val lines = TablatureGenerator.STRING_LABELS.map { StringBuilder("$it|-") }
    for (note in notes) {
        val fretStr = note.fret.toString()
        val colWidth = fretStr.length + 1
        for (s in 0..5) {
            if (s == note.stringIndex) {
                lines[s].append(fretStr).append("-")
            } else {
                lines[s].append("-".repeat(colWidth))
            }
        }
    }
    lines.forEach { it.append("|") }
    return lines.joinToString("\n") { it.toString() }
}
