package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GuitarMode
import com.example.model.NoteName
import com.example.model.TabNote
import com.example.theory.TablatureGenerator
import com.example.ui.theme.FretboardInkInlay
import com.example.ui.theme.FretboardInkNut
import com.example.ui.theme.FretboardInkWire
import com.example.ui.theme.FretboardPaperBg
import com.example.ui.theme.GuitarInkString
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperSurface

@Composable
fun InteractiveFretboardView(
    mode: GuitarMode,
    root: NoteName,
    highlightedPatternNotes: List<TabNote>,
    activeStepIndex: Int?,
    showDegrees: Boolean,
    onFretNoteClick: (TabNote) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxFret = 15
    val fretWidth = 44.dp
    val openColWidth = 34.dp
    val rowHeight = 28.dp
    val boardHeight = rowHeight * 6
    val totalWidth = openColWidth + fretWidth * maxFret

    val fretboardMap = remember(mode.id, root.pitchClass) {
        TablatureGenerator.getFretboardMap(mode, root, maxFret)
    }

    val patternPositions = remember(highlightedPatternNotes) {
        highlightedPatternNotes.map { it.stringIndex to it.fret }.toSet()
    }
    val activePlayingNote = remember(highlightedPatternNotes, activeStepIndex) {
        if (activeStepIndex == null) null
        else highlightedPatternNotes.firstOrNull { it.stepIndex == activeStepIndex }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.4.dp, InkBlack, RoundedCornerShape(3.dp))
            .background(PaperSurface, RoundedCornerShape(3.dp))
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 10.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .width(totalWidth)
                        .height(boardHeight)
                        .border(1.2.dp, InkBlack, RoundedCornerShape(2.dp))
                        .background(FretboardPaperBg, RoundedCornerShape(2.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val openPx = openColWidth.toPx()
                        val fretPx = fretWidth.toPx()
                        val stringStepPx = size.height / 6f

                        // Inlays (3, 5, 7, 9, 12, 15)
                        val singleInlays = listOf(3, 5, 7, 9, 15)
                        singleInlays.forEach { fretNum ->
                            val cx = openPx + (fretNum - 0.5f) * fretPx
                            drawCircle(
                                color = FretboardInkInlay,
                                radius = 5.dp.toPx(),
                                center = Offset(cx, size.height / 2f)
                            )
                        }
                        val cx12 = openPx + 11.5f * fretPx
                        drawCircle(
                            color = FretboardInkInlay,
                            radius = 5.dp.toPx(),
                            center = Offset(cx12, stringStepPx * 1.5f)
                        )
                        drawCircle(
                            color = FretboardInkInlay,
                            radius = 5.dp.toPx(),
                            center = Offset(cx12, stringStepPx * 4.5f)
                        )

                        // Nut
                        drawLine(
                            color = FretboardInkNut,
                            start = Offset(openPx, 0f),
                            end = Offset(openPx, size.height),
                            strokeWidth = 3.5.dp.toPx()
                        )

                        // Fret wires
                        for (f in 1..maxFret) {
                            val x = openPx + f * fretPx
                            drawLine(
                                color = FretboardInkWire,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.1.dp.toPx()
                            )
                        }

                        // Strings
                        for (s in 0..5) {
                            val y = stringStepPx * s + stringStepPx / 2f
                            val thickness = (0.9f + s * 0.25f).dp.toPx()
                            drawLine(
                                color = GuitarInkString.copy(alpha = 0.72f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = thickness
                            )
                        }
                    }

                    // Fret dots
                    for (s in 0..5) {
                        for (f in 0..maxFret) {
                            val note = fretboardMap[s to f] ?: continue
                            val inPattern = (s to f) in patternPositions
                            val isPlaying = activePlayingNote?.stringIndex == s && activePlayingNote.fret == f

                            val xCenter = if (f == 0) {
                                openColWidth / 2
                            } else {
                                openColWidth + fretWidth * (f - 0.5f)
                            }
                            val yCenter = rowHeight * s + rowHeight / 2

                            val badgeSize = if (isPlaying) 24.dp else if (inPattern) 22.dp else 17.dp
                            val bgColor = when {
                                isPlaying -> InkAccentRed
                                note.isRoot -> InkBlack
                                inPattern -> PaperSurface
                                else -> FretboardPaperBg.copy(alpha = 0.92f)
                            }
                            val fgColor = when {
                                isPlaying || note.isRoot -> PaperSurface
                                inPattern -> InkBlack
                                else -> InkMuted
                            }

                            Box(
                                modifier = Modifier
                                    .offset(
                                        x = xCenter - badgeSize / 2,
                                        y = yCenter - badgeSize / 2
                                    )
                                    .size(badgeSize)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .then(
                                        if (!isPlaying && !note.isRoot && note.isCharacteristic) {
                                            Modifier.inkHatchFill(InkBlack.copy(alpha = 0.25f), 3.dp)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .border(
                                        width = if (isPlaying || inPattern || note.isRoot) 1.4.dp else 0.9.dp,
                                        color = if (isPlaying) InkAccentRed else if (inPattern || note.isRoot) InkBlack else InkMuted.copy(alpha = 0.65f),
                                        shape = CircleShape
                                    )
                                    .clickable { onFretNoteClick(note) }
                                    .testTag("fret_note_${s}_$f"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showDegrees) note.degreeLabel else note.noteName.shortLabel,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = if (note.isRoot || isPlaying || inPattern) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = if (inPattern || isPlaying) 8.5.sp else 7.5.sp,
                                    color = fgColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                // Fret numbers
                Row(modifier = Modifier.width(totalWidth)) {
                    Box(
                        modifier = Modifier.width(openColWidth),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "0",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }
                    for (f in 1..maxFret) {
                        val isMarker = f in setOf(3, 5, 7, 9, 12, 15)
                        Box(
                            modifier = Modifier.width(fretWidth),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = f.toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (isMarker) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                color = if (isMarker) InkBlack else InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
