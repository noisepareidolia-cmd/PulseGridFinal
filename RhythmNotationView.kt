package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RhythmSymbol
import com.example.model.RhythmTimeSignature
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkAccentTeal
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperSurfaceLow
import kotlin.math.floor

@Composable
fun RhythmSymbolIcon(
    symbol: RhythmSymbol,
    inkColor: Color = InkBlack,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val noteY = h * 0.70f
        val headRx = (w * 0.135f).coerceIn(3.5.dp.toPx(), 7.dp.toPx())
        val headRy = headRx * 0.70f
        val stemH = h * 0.44f

        when (symbol) {
            RhythmSymbol.WHOLE -> {
                drawNoteHead(
                    center = Offset(w * 0.5f, h * 0.54f),
                    rx = headRx * 1.15f,
                    ry = headRy * 1.1f,
                    filled = false,
                    color = inkColor,
                    strokeWidth = 2.dp.toPx()
                )
            }
            RhythmSymbol.HALF -> {
                val cx = w * 0.46f
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = false, color = inkColor, strokeWidth = 1.9.dp.toPx())
                drawLine(inkColor, Offset(cx + headRx * 0.85f, noteY - headRy * 0.25f), Offset(cx + headRx * 0.85f, noteY - stemH), 1.9.dp.toPx(), cap = StrokeCap.Round)
            }
            RhythmSymbol.DOTTED_HALF -> {
                val cx = w * 0.40f
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = false, color = inkColor, strokeWidth = 1.9.dp.toPx())
                drawLine(inkColor, Offset(cx + headRx * 0.85f, noteY - headRy * 0.25f), Offset(cx + headRx * 0.85f, noteY - stemH), 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(inkColor, 2.2.dp.toPx(), Offset(cx + headRx * 1.8f, noteY))
            }
            RhythmSymbol.QUARTER -> {
                val cx = w * 0.46f
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(cx + headRx * 0.85f, noteY), Offset(cx + headRx * 0.85f, noteY - stemH), 1.9.dp.toPx(), cap = StrokeCap.Round)
            }
            RhythmSymbol.DOTTED_QUARTER -> {
                val cx = w * 0.40f
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(cx + headRx * 0.85f, noteY), Offset(cx + headRx * 0.85f, noteY - stemH), 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(inkColor, 2.2.dp.toPx(), Offset(cx + headRx * 1.8f, noteY))
            }
            RhythmSymbol.DOTTED_EIGHTH -> {
                val cx = w * 0.36f
                val stemX = cx + headRx * 0.85f
                val topY = noteY - stemH
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(stemX, noteY), Offset(stemX, topY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawFlag(stemX, topY, stemH * 0.46f, inkColor)
                drawCircle(inkColor, 2.1.dp.toPx(), Offset(cx + headRx * 1.8f, noteY + 1.dp.toPx()))
            }
            RhythmSymbol.EIGHTH -> {
                val cx = w * 0.40f
                val stemX = cx + headRx * 0.85f
                val topY = noteY - stemH
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(stemX, noteY), Offset(stemX, topY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawFlag(stemX, topY, stemH * 0.48f, inkColor)
            }
            RhythmSymbol.SIXTEENTH -> {
                val cx = w * 0.40f
                val stemX = cx + headRx * 0.85f
                val topY = noteY - stemH
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(stemX, noteY), Offset(stemX, topY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawFlag(stemX, topY, stemH * 0.40f, inkColor)
                drawFlag(stemX, topY + stemH * 0.22f, stemH * 0.36f, inkColor)
            }
            RhythmSymbol.THIRTY_SECOND -> {
                val cx = w * 0.40f
                val stemX = cx + headRx * 0.85f
                val topY = noteY - stemH * 1.08f
                drawNoteHead(Offset(cx, noteY), headRx, headRy, filled = true, color = inkColor)
                drawLine(inkColor, Offset(stemX, noteY), Offset(stemX, topY), 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawFlag(stemX, topY, stemH * 0.34f, inkColor)
                drawFlag(stemX, topY + stemH * 0.18f, stemH * 0.32f, inkColor)
                drawFlag(stemX, topY + stemH * 0.36f, stemH * 0.30f, inkColor)
            }
            RhythmSymbol.TRIPLET_GROUP -> {
                drawTupletIcon(count = 3, doubleBeam = false, label = "3", w = w, h = h, noteY = noteY, stemH = stemH, inkColor = inkColor, textMeasurer = textMeasurer)
            }
            RhythmSymbol.QUARTER_TRIPLET -> {
                val xs = listOf(w * 0.22f, w * 0.48f, w * 0.74f)
                val r = (w * 0.085f).coerceIn(2.6.dp.toPx(), 4.8.dp.toPx())
                val topY = noteY - stemH * 0.78f
                xs.forEach { cx ->
                    drawNoteHead(Offset(cx, noteY), r, r * 0.72f, filled = true, color = inkColor)
                    val sx = cx + r * 0.82f
                    drawLine(inkColor, Offset(sx, noteY), Offset(sx, topY + 5.dp.toPx()), 1.5.dp.toPx(), cap = StrokeCap.Round)
                }
                val bracketY = topY - 1.dp.toPx()
                val bx1 = xs.first() - r
                val bx2 = xs.last() + r * 1.2f
                drawLine(inkColor, Offset(bx1, bracketY + 4.dp.toPx()), Offset(bx1, bracketY), 1.3.dp.toPx())
                drawLine(inkColor, Offset(bx2, bracketY + 4.dp.toPx()), Offset(bx2, bracketY), 1.3.dp.toPx())
                drawLine(inkColor, Offset(bx1, bracketY), Offset(w * 0.41f, bracketY), 1.3.dp.toPx())
                drawLine(inkColor, Offset(w * 0.59f, bracketY), Offset(bx2, bracketY), 1.3.dp.toPx())
                val tLayout = textMeasurer.measure(
                    "3",
                    TextStyle(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = inkColor)
                )
                drawText(tLayout, topLeft = Offset((w - tLayout.size.width) * 0.5f, (bracketY - tLayout.size.height * 0.5f).coerceAtLeast(0f)))
            }
            RhythmSymbol.QUINTUPLET_GROUP -> {
                drawTupletIcon(count = 5, doubleBeam = true, label = "5", w = w, h = h, noteY = noteY, stemH = stemH, inkColor = inkColor, textMeasurer = textMeasurer)
            }
            RhythmSymbol.SEXTOLET_GROUP -> {
                drawTupletIcon(count = 6, doubleBeam = true, label = "6", w = w, h = h, noteY = noteY, stemH = stemH, inkColor = inkColor, textMeasurer = textMeasurer)
            }
            RhythmSymbol.SEPTUPLET_GROUP -> {
                drawTupletIcon(count = 7, doubleBeam = true, label = "7", w = w, h = h, noteY = noteY, stemH = stemH, inkColor = inkColor, textMeasurer = textMeasurer)
            }
            RhythmSymbol.SYNCOPATION_EIGHTH -> {
                val r = (w * 0.088f).coerceIn(2.6.dp.toPx(), 4.8.dp.toPx())
                val topY = noteY - stemH * 0.80f
                val xs = listOf(w * 0.20f, w * 0.48f, w * 0.78f)
                xs.forEachIndexed { idx, cx ->
                    drawNoteHead(Offset(cx, noteY), r, r * 0.72f, filled = true, color = inkColor)
                    val sx = cx + r * 0.82f
                    drawLine(inkColor, Offset(sx, noteY), Offset(sx, topY), 1.5.dp.toPx(), cap = StrokeCap.Round)
                    if (idx == 0 || idx == 2) {
                        drawFlag(sx, topY, stemH * 0.4f, inkColor)
                    }
                }
            }
            RhythmSymbol.WHOLE_REST -> {
                val lineY = h * 0.42f
                drawLine(inkColor, Offset(w * 0.2f, lineY), Offset(w * 0.8f, lineY), 1.5.dp.toPx())
                drawRect(inkColor, topLeft = Offset(w * 0.34f, lineY), size = Size(w * 0.32f, h * 0.14f))
            }
            RhythmSymbol.HALF_REST -> {
                val lineY = h * 0.58f
                drawLine(inkColor, Offset(w * 0.2f, lineY), Offset(w * 0.8f, lineY), 1.5.dp.toPx())
                drawRect(inkColor, topLeft = Offset(w * 0.34f, lineY - h * 0.14f), size = Size(w * 0.32f, h * 0.14f))
            }
            RhythmSymbol.QUARTER_REST -> {
                drawQuarterRest(center = Offset(w * 0.5f, h * 0.52f), height = h * 0.54f, color = inkColor)
            }
            RhythmSymbol.EIGHTH_REST -> {
                drawEighthRest(center = Offset(w * 0.5f, h * 0.54f), height = h * 0.44f, color = inkColor)
            }
            RhythmSymbol.SIXTEENTH_REST -> {
                drawSixteenthRest(center = Offset(w * 0.5f, h * 0.54f), height = h * 0.52f, color = inkColor)
            }
        }
    }
}

private fun DrawScope.drawTupletIcon(
    count: Int,
    doubleBeam: Boolean,
    label: String,
    w: Float,
    h: Float,
    noteY: Float,
    stemH: Float,
    inkColor: Color,
    textMeasurer: TextMeasurer
) {
    val startX = w * 0.16f
    val endX = w * 0.82f
    val r = ((endX - startX) / (count * 2.5f)).coerceIn(2.0.dp.toPx(), 4.2.dp.toPx())
    val topY = noteY - stemH * 0.78f
    val stemXs = mutableListOf<Float>()

    for (k in 0 until count) {
        val cx = if (count == 1) w * 0.5f else startX + (endX - startX) * (k.toFloat() / (count - 1))
        drawNoteHead(Offset(cx, noteY), r, r * 0.74f, filled = true, color = inkColor)
        val sx = cx + r * 0.80f
        stemXs.add(sx)
        drawLine(inkColor, Offset(sx, noteY), Offset(sx, topY), 1.35.dp.toPx(), cap = StrokeCap.Round)
    }

    drawLine(
        color = inkColor,
        start = Offset(stemXs.first() - 0.5.dp.toPx(), topY),
        end = Offset(stemXs.last() + 0.5.dp.toPx(), topY),
        strokeWidth = 2.4.dp.toPx()
    )
    if (doubleBeam) {
        drawLine(
            color = inkColor,
            start = Offset(stemXs.first() - 0.5.dp.toPx(), topY + 4.dp.toPx()),
            end = Offset(stemXs.last() + 0.5.dp.toPx(), topY + 4.dp.toPx()),
            strokeWidth = 2.1.dp.toPx()
        )
    }

    val layout = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            color = inkColor
        )
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset((w - layout.size.width) * 0.5f, (topY - layout.size.height - 1.dp.toPx()).coerceAtLeast(0f))
    )
}

private data class PositionedSymbol(
    val index: Int,
    val symbol: RhythmSymbol,
    val onsetBeats: Double,
    val endBeats: Double
)

/**
 * Interactive 4/4 measure notebook staff rendering handwritten musical rhythm notation
 * with automatic eighth/sixteenth/thirty-second beaming, tuplets (3, 5, 6, 7), quarter triplets,
 * syncopations, all rests, beat grid, playback highlight, and tap-to-remove interaction.
 */
@Composable
fun RhythmMeasureCanvas(
    pattern: List<RhythmSymbol>,
    timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
    activeSymbolIndex: Int? = null,
    activeBeatPulse: Int? = null,
    itemCorrectness: List<Boolean>? = null,
    placeholderHint: String? = null,
    onRemoveItemAt: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val positioned = buildList {
        var cursor = 0.0
        pattern.forEachIndexed { idx, sym ->
            add(PositionedSymbol(idx, sym, cursor, cursor + sym.beats))
            cursor += sym.beats
        }
    }

    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(shape)
            .background(PaperSurfaceLow)
            .border(1.4.dp, InkBlack, shape)
            .then(
                if (onRemoveItemAt != null) {
                    Modifier.pointerInput(positioned, timeSignature) {
                        detectTapGestures { offset ->
                            val leftMargin = 38.dp.toPx()
                            val rightMargin = 14.dp.toPx()
                            val usableW = (size.width - leftMargin - rightMargin).coerceAtLeast(1f)
                            val beatX = ((offset.x - leftMargin) / usableW) * timeSignature.measureBeats
                            val hit = positioned.firstOrNull { beatX >= it.onsetBeats - 0.12 && beatX <= it.endBeats + 0.05 }
                            if (hit != null) {
                                onRemoveItemAt(hit.index)
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val leftMargin = 38.dp.toPx()
            val rightMargin = 14.dp.toPx()
            val usableW = (w - leftMargin - rightMargin).coerceAtLeast(1f)

            val staffY = h * 0.64f
            val stemTopBaseY = h * 0.25f
            val headRx = 6.0.dp.toPx()
            val headRy = 4.2.dp.toPx()

            val totalMeasureBeats = timeSignature.measureBeats.coerceAtLeast(0.5)
            fun beatToX(beats: Double): Float =
                leftMargin + ((beats / totalMeasureBeats).toFloat() * usableW)

            // Time signature stacked numbers at left
            val sigStyle = TextStyle(
                fontFamily = CaveatFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = InkBlack
            )
            val topSig = textMeasurer.measure(timeSignature.topNumber.toString(), sigStyle)
            val botSig = textMeasurer.measure(timeSignature.bottomNumber.toString(), sigStyle)
            drawText(topSig, topLeft = Offset(10.dp.toPx(), staffY - topSig.size.height + 2.dp.toPx()))
            drawText(botSig, topLeft = Offset(10.dp.toPx(), staffY - 4.dp.toPx()))

            // Vertical start barline
            drawLine(
                color = InkBlack,
                start = Offset(leftMargin - 6.dp.toPx(), h * 0.22f),
                end = Offset(leftMargin - 6.dp.toPx(), h * 0.80f),
                strokeWidth = 2.dp.toPx()
            )

            // Beat grid lines & beat labels
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
            val gridCount = timeSignature.gridDivisions
            val gridStep = timeSignature.gridStepBeats
            for (gridIdx in 0 until gridCount) {
                val bx = beatToX(gridIdx * gridStep)
                val isPulsed = activeBeatPulse == (gridIdx + 1)
                val isCompoundMid = timeSignature == RhythmTimeSignature.SIX_EIGHT && gridIdx == 3
                if (gridIdx > 0) {
                    drawLine(
                        color = when {
                            isPulsed -> InkAccentRed.copy(alpha = 0.65f)
                            isCompoundMid -> InkBlack.copy(alpha = 0.28f)
                            timeSignature == RhythmTimeSignature.SIX_EIGHT -> InkBlack.copy(alpha = 0.10f)
                            else -> InkBlack.copy(alpha = 0.16f)
                        },
                        start = Offset(bx, h * 0.18f),
                        end = Offset(bx, h * 0.82f),
                        strokeWidth = if (isPulsed || isCompoundMid) 1.5.dp.toPx() else 1.dp.toPx(),
                        pathEffect = if (isPulsed) null else dashEffect
                    )
                }
                val beatNumLayout = textMeasurer.measure(
                    text = "${gridIdx + 1}",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = if (isPulsed) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp,
                        color = if (isPulsed) InkAccentRed else InkMuted
                    )
                )
                drawText(
                    beatNumLayout,
                    topLeft = Offset(bx + 2.dp.toPx(), h * 0.83f)
                )
            }

            // End barline (double barline if measure is full)
            val totalBeats = positioned.lastOrNull()?.endBeats ?: 0.0
            val endX = w - rightMargin
            val isBarFull = totalBeats >= totalMeasureBeats - 0.01
            drawLine(
                color = InkBlack,
                start = Offset(endX, h * 0.22f),
                end = Offset(endX, h * 0.80f),
                strokeWidth = if (isBarFull) 2.6.dp.toPx() else 1.4.dp.toPx()
            )
            if (isBarFull) {
                drawLine(
                    color = InkBlack,
                    start = Offset(endX - 4.5.dp.toPx(), h * 0.22f),
                    end = Offset(endX - 4.5.dp.toPx(), h * 0.80f),
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            // Main single-line rhythmic staff
            drawLine(
                color = InkBlack.copy(alpha = 0.72f),
                start = Offset(leftMargin - 6.dp.toPx(), staffY),
                end = Offset(endX, staffY),
                strokeWidth = 1.3.dp.toPx()
            )

            // Empty placeholder hint
            if (positioned.isEmpty() && !placeholderHint.isNullOrBlank()) {
                val hintLayout = textMeasurer.measure(
                    text = placeholderHint,
                    style = TextStyle(
                        fontFamily = CaveatFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = InkMuted
                    )
                )
                drawText(
                    hintLayout,
                    topLeft = Offset(
                        leftMargin + ((usableW - hintLayout.size.width) / 2f).coerceAtLeast(8f),
                        staffY - hintLayout.size.height - 6.dp.toPx()
                    )
                )
                return@Canvas
            }

            // Identify beamed groups (adjacent EIGHTH, SIXTEENTH, or THIRTY_SECOND within same integer beat)
            val beamedHandled = BooleanArray(positioned.size)

            var i = 0
            while (i < positioned.size) {
                val item = positioned[i]
                val sym = item.symbol

                if (!beamedHandled[i] && (sym == RhythmSymbol.EIGHTH || sym == RhythmSymbol.SIXTEENTH || sym == RhythmSymbol.THIRTY_SECOND)) {
                    val bucketSize = if (timeSignature == RhythmTimeSignature.SIX_EIGHT && sym == RhythmSymbol.EIGHTH) {
                        1.5
                    } else if (timeSignature == RhythmTimeSignature.SIX_EIGHT) {
                        0.5
                    } else {
                        1.0
                    }
                    val beatBucket = floor((item.onsetBeats + 0.001) / bucketSize).toInt()
                    val group = mutableListOf(item)
                    var j = i + 1
                    while (j < positioned.size) {
                        val cand = positioned[j]
                        if (cand.symbol == sym && floor((cand.onsetBeats + 0.001) / bucketSize).toInt() == beatBucket) {
                            group.add(cand)
                            j++
                        } else {
                            break
                        }
                    }
                    if (group.size >= 2) {
                        group.forEach { beamedHandled[it.index] = true }
                        val beamCount = when (sym) {
                            RhythmSymbol.THIRTY_SECOND -> 3
                            RhythmSymbol.SIXTEENTH -> 2
                            else -> 1
                        }
                        drawBeamedGroup(
                            group = group,
                            beamCount = beamCount,
                            beatToX = ::beatToX,
                            staffY = staffY,
                            stemTopY = stemTopBaseY,
                            headRx = headRx,
                            headRy = headRy,
                            activeSymbolIndex = activeSymbolIndex,
                            itemCorrectness = itemCorrectness
                        )
                        i = j
                        continue
                    }
                }

                // Draw individual symbol or tuplet group
                val color = symbolColor(item.index, activeSymbolIndex, itemCorrectness)
                val cx = beatToX(item.onsetBeats + (sym.beats.coerceAtMost(0.5) * 0.38))
                    .coerceIn(leftMargin + 8.dp.toPx(), endX - 10.dp.toPx())

                if (activeSymbolIndex == item.index) {
                    drawRect(
                        color = InkAccentRed.copy(alpha = 0.12f),
                        topLeft = Offset(beatToX(item.onsetBeats), h * 0.14f),
                        size = Size((beatToX(item.endBeats) - beatToX(item.onsetBeats)).coerceAtLeast(18.dp.toPx()), h * 0.68f)
                    )
                }

                when (sym) {
                    RhythmSymbol.WHOLE -> {
                        drawNoteHead(Offset(cx, staffY), headRx * 1.15f, headRy * 1.08f, filled = false, color = color, strokeWidth = 2.dp.toPx())
                    }
                    RhythmSymbol.HALF -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = false, color = color, strokeWidth = 1.9.dp.toPx())
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY - headRy * 0.25f), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                    }
                    RhythmSymbol.DOTTED_HALF -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = false, color = color, strokeWidth = 1.9.dp.toPx())
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY - headRy * 0.25f), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(color, 2.2.dp.toPx(), Offset(cx + headRx * 1.8f, staffY - 4.dp.toPx()))
                    }
                    RhythmSymbol.QUARTER -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = true, color = color)
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                    }
                    RhythmSymbol.DOTTED_QUARTER -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = true, color = color)
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(color, 2.2.dp.toPx(), Offset(cx + headRx * 1.8f, staffY - 4.dp.toPx()))
                    }
                    RhythmSymbol.DOTTED_EIGHTH -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = true, color = color)
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                        drawFlag(sx, stemTopBaseY, (staffY - stemTopBaseY) * 0.48f, color)
                        drawCircle(color, 2.1.dp.toPx(), Offset(cx + headRx * 1.8f, staffY - 4.dp.toPx()))
                    }
                    RhythmSymbol.EIGHTH -> {
                        drawNoteHead(Offset(cx, staffY), headRx, headRy, filled = true, color = color)
                        val sx = cx + headRx * 0.85f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.9.dp.toPx(), cap = StrokeCap.Round)
                        drawFlag(sx, stemTopBaseY, (staffY - stemTopBaseY) * 0.48f, color)
                    }
                    RhythmSymbol.SIXTEENTH -> {
                        drawNoteHead(Offset(cx, staffY), headRx * 0.9f, headRy * 0.9f, filled = true, color = color)
                        val sx = cx + headRx * 0.78f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.8.dp.toPx(), cap = StrokeCap.Round)
                        drawFlag(sx, stemTopBaseY, (staffY - stemTopBaseY) * 0.40f, color)
                        drawFlag(sx, stemTopBaseY + 7.dp.toPx(), (staffY - stemTopBaseY) * 0.35f, color)
                    }
                    RhythmSymbol.THIRTY_SECOND -> {
                        drawNoteHead(Offset(cx, staffY), headRx * 0.82f, headRy * 0.82f, filled = true, color = color)
                        val sx = cx + headRx * 0.72f
                        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.7.dp.toPx(), cap = StrokeCap.Round)
                        drawFlag(sx, stemTopBaseY, (staffY - stemTopBaseY) * 0.34f, color)
                        drawFlag(sx, stemTopBaseY + 6.dp.toPx(), (staffY - stemTopBaseY) * 0.32f, color)
                        drawFlag(sx, stemTopBaseY + 12.dp.toPx(), (staffY - stemTopBaseY) * 0.30f, color)
                    }
                    RhythmSymbol.TRIPLET_GROUP -> {
                        drawMeasureTuplet(
                            count = 3, beamCount = 1, label = "3",
                            startBeats = item.onsetBeats, spanBeats = item.symbol.beats,
                            beatToX = ::beatToX, staffY = staffY, stemTopY = stemTopBaseY + 6.dp.toPx(),
                            headRx = headRx * 0.82f, headRy = headRy * 0.82f,
                            color = color, textMeasurer = textMeasurer
                        )
                    }
                    RhythmSymbol.QUARTER_TRIPLET -> {
                        val tRx = headRx * 0.95f
                        val tRy = headRy * 0.95f
                        val stemXs = mutableListOf<Float>()
                        for (k in 0..2) {
                            val subBeat = item.onsetBeats + 0.18 + k * (item.symbol.beats / 3.0)
                            val ncx = beatToX(subBeat)
                            drawNoteHead(Offset(ncx, staffY), tRx, tRy, filled = true, color = color)
                            val sx = ncx + tRx * 0.85f
                            stemXs.add(sx)
                            drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY + 6.dp.toPx()), 1.8.dp.toPx(), cap = StrokeCap.Round)
                        }
                        val bracketY = stemTopBaseY - 2.dp.toPx()
                        val bx1 = beatToX(item.onsetBeats + 0.12)
                        val bx2 = stemXs.last() + 4.dp.toPx()
                        val mid = (bx1 + bx2) / 2f
                        drawLine(color, Offset(bx1, bracketY + 6.dp.toPx()), Offset(bx1, bracketY), 1.5.dp.toPx())
                        drawLine(color, Offset(bx2, bracketY + 6.dp.toPx()), Offset(bx2, bracketY), 1.5.dp.toPx())
                        drawLine(color, Offset(bx1, bracketY), Offset(mid - 9.dp.toPx(), bracketY), 1.5.dp.toPx())
                        drawLine(color, Offset(mid + 9.dp.toPx(), bracketY), Offset(bx2, bracketY), 1.5.dp.toPx())
                        val triLayout = textMeasurer.measure(
                            "3",
                            TextStyle(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = color)
                        )
                        drawText(triLayout, topLeft = Offset(mid - triLayout.size.width / 2f, bracketY - triLayout.size.height * 0.55f))
                    }
                    RhythmSymbol.QUINTUPLET_GROUP -> {
                        drawMeasureTuplet(
                            count = 5, beamCount = 2, label = "5",
                            startBeats = item.onsetBeats, spanBeats = item.symbol.beats,
                            beatToX = ::beatToX, staffY = staffY, stemTopY = stemTopBaseY + 6.dp.toPx(),
                            headRx = headRx * 0.66f, headRy = headRy * 0.66f,
                            color = color, textMeasurer = textMeasurer
                        )
                    }
                    RhythmSymbol.SEXTOLET_GROUP -> {
                        drawMeasureTuplet(
                            count = 6, beamCount = 2, label = "6",
                            startBeats = item.onsetBeats, spanBeats = item.symbol.beats,
                            beatToX = ::beatToX, staffY = staffY, stemTopY = stemTopBaseY + 6.dp.toPx(),
                            headRx = headRx * 0.60f, headRy = headRy * 0.60f,
                            color = color, textMeasurer = textMeasurer
                        )
                    }
                    RhythmSymbol.SEPTUPLET_GROUP -> {
                        drawMeasureTuplet(
                            count = 7, beamCount = 2, label = "7",
                            startBeats = item.onsetBeats, spanBeats = item.symbol.beats,
                            beatToX = ::beatToX, staffY = staffY, stemTopY = stemTopBaseY + 6.dp.toPx(),
                            headRx = headRx * 0.54f, headRy = headRy * 0.54f,
                            color = color, textMeasurer = textMeasurer
                        )
                    }
                    RhythmSymbol.SYNCOPATION_EIGHTH -> {
                        val offsets = listOf(0.14, 0.55, 1.55)
                        val sRx = headRx * 0.92f
                        val sRy = headRy * 0.92f
                        offsets.forEachIndexed { idx, rel ->
                            val ncx = beatToX(item.onsetBeats + rel)
                            drawNoteHead(Offset(ncx, staffY), sRx, sRy, filled = true, color = color)
                            val sx = ncx + sRx * 0.85f
                            drawLine(color, Offset(sx, staffY), Offset(sx, stemTopBaseY), 1.8.dp.toPx(), cap = StrokeCap.Round)
                            if (idx == 0 || idx == 2) {
                                drawFlag(sx, stemTopBaseY, (staffY - stemTopBaseY) * 0.45f, color)
                            }
                        }
                    }
                    RhythmSymbol.WHOLE_REST -> {
                        val rx = beatToX(item.onsetBeats + 1.8)
                        drawRect(color, topLeft = Offset(rx, staffY - 20.dp.toPx()), size = Size(22.dp.toPx(), 8.dp.toPx()))
                        drawLine(color, Offset(rx - 8.dp.toPx(), staffY - 20.dp.toPx()), Offset(rx + 30.dp.toPx(), staffY - 20.dp.toPx()), 1.4.dp.toPx())
                    }
                    RhythmSymbol.HALF_REST -> {
                        val rx = beatToX(item.onsetBeats + 0.85)
                        drawLine(color, Offset(rx - 8.dp.toPx(), staffY - 8.dp.toPx()), Offset(rx + 28.dp.toPx(), staffY - 8.dp.toPx()), 1.4.dp.toPx())
                        drawRect(color, topLeft = Offset(rx, staffY - 16.dp.toPx()), size = Size(20.dp.toPx(), 8.dp.toPx()))
                    }
                    RhythmSymbol.QUARTER_REST -> {
                        val rx = beatToX(item.onsetBeats + 0.45)
                        drawQuarterRest(Offset(rx, staffY - 2.dp.toPx()), height = 30.dp.toPx(), color = color)
                    }
                    RhythmSymbol.EIGHTH_REST -> {
                        val rx = beatToX(item.onsetBeats + 0.25)
                        drawEighthRest(Offset(rx, staffY - 2.dp.toPx()), height = 22.dp.toPx(), color = color)
                    }
                    RhythmSymbol.SIXTEENTH_REST -> {
                        val rx = beatToX(item.onsetBeats + 0.14)
                        drawSixteenthRest(Offset(rx, staffY - 2.dp.toPx()), height = 26.dp.toPx(), color = color)
                    }
                }
                i++
            }
        }
    }
}

private fun DrawScope.drawMeasureTuplet(
    count: Int,
    beamCount: Int,
    label: String,
    startBeats: Double,
    spanBeats: Double,
    beatToX: (Double) -> Float,
    staffY: Float,
    stemTopY: Float,
    headRx: Float,
    headRy: Float,
    color: Color,
    textMeasurer: TextMeasurer
) {
    val margin = 0.09
    val usableSpan = (spanBeats - margin * 2).coerceAtLeast(0.2)
    val stemXs = mutableListOf<Float>()
    for (k in 0 until count) {
        val frac = if (count == 1) 0.5 else k.toDouble() / (count - 1)
        val ncx = beatToX(startBeats + margin + usableSpan * frac)
        drawNoteHead(Offset(ncx, staffY), headRx, headRy, filled = true, color = color)
        val sx = ncx + headRx * 0.80f
        stemXs.add(sx)
        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopY), 1.45.dp.toPx(), cap = StrokeCap.Round)
    }

    for (b in 0 until beamCount) {
        val by = stemTopY + b * 4.5.dp.toPx()
        drawLine(
            color = color,
            start = Offset(stemXs.first() - 0.5.dp.toPx(), by),
            end = Offset(stemXs.last() + 0.5.dp.toPx(), by),
            strokeWidth = 2.6.dp.toPx()
        )
    }

    val numLayout = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = color
        )
    )
    drawText(
        numLayout,
        topLeft = Offset((stemXs.first() + stemXs.last()) / 2f - numLayout.size.width / 2f, stemTopY - numLayout.size.height - 1.dp.toPx())
    )
}

private fun symbolColor(
    index: Int,
    activeSymbolIndex: Int?,
    itemCorrectness: List<Boolean>?
): Color {
    if (activeSymbolIndex == index) return InkAccentRed
    val status = itemCorrectness?.getOrNull(index)
    if (status != null) {
        return if (status) InkAccentTeal else InkAccentRed
    }
    return InkBlack
}

private fun DrawScope.drawBeamedGroup(
    group: List<PositionedSymbol>,
    beamCount: Int,
    beatToX: (Double) -> Float,
    staffY: Float,
    stemTopY: Float,
    headRx: Float,
    headRy: Float,
    activeSymbolIndex: Int?,
    itemCorrectness: List<Boolean>?
) {
    val scale = when {
        beamCount >= 3 -> 0.52f
        beamCount == 2 -> 0.72f
        else -> 0.90f
    }
    val rx = headRx * scale
    val ry = headRy * scale
    val stemXs = mutableListOf<Float>()

    group.forEach { item ->
        val color = symbolColor(item.index, activeSymbolIndex, itemCorrectness)
        val ncx = beatToX(item.onsetBeats + item.symbol.beats * 0.42)
        if (activeSymbolIndex == item.index) {
            drawRect(
                color = InkAccentRed.copy(alpha = 0.14f),
                topLeft = Offset(beatToX(item.onsetBeats), stemTopY - 6.dp.toPx()),
                size = Size((beatToX(item.endBeats) - beatToX(item.onsetBeats)).coerceAtLeast(8.dp.toPx()), staffY - stemTopY + 18.dp.toPx())
            )
        }
        drawNoteHead(Offset(ncx, staffY), rx, ry, filled = true, color = color)
        val sx = ncx + rx * 0.82f
        stemXs.add(sx)
        drawLine(color, Offset(sx, staffY), Offset(sx, stemTopY), if (beamCount >= 3) 1.3.dp.toPx() else 1.7.dp.toPx(), cap = StrokeCap.Round)
    }

    val beamColor = if (group.any { activeSymbolIndex == it.index }) {
        InkAccentRed
    } else if (itemCorrectness != null) {
        if (group.all { itemCorrectness.getOrNull(it.index) == true }) InkAccentTeal else InkAccentRed
    } else {
        InkBlack
    }

    val gap = if (beamCount >= 3) 4.2.dp.toPx() else 5.8.dp.toPx()
    val thickness = if (beamCount >= 3) 2.2.dp.toPx() else 3.0.dp.toPx()
    for (b in 0 until beamCount) {
        val by = stemTopY + b * gap
        drawLine(
            color = beamColor,
            start = Offset(stemXs.first() - 0.5.dp.toPx(), by),
            end = Offset(stemXs.last() + 0.5.dp.toPx(), by),
            strokeWidth = thickness
        )
    }
}

private fun DrawScope.drawNoteHead(
    center: Offset,
    rx: Float,
    ry: Float,
    filled: Boolean,
    color: Color,
    strokeWidth: Float = 2.dp.toPx()
) {
    withTransform({
        rotate(degrees = -18f, pivot = center)
    }) {
        val topLeft = Offset(center.x - rx, center.y - ry)
        val ovalSize = Size(rx * 2f, ry * 2f)
        if (filled) {
            drawOval(color = color, topLeft = topLeft, size = ovalSize)
        } else {
            drawOval(color = color, topLeft = topLeft, size = ovalSize, style = Stroke(width = strokeWidth))
        }
    }
}

private fun DrawScope.drawFlag(stemX: Float, topY: Float, flagLen: Float, color: Color) {
    val path = Path().apply {
        moveTo(stemX, topY)
        cubicTo(
            stemX + flagLen * 0.55f, topY + flagLen * 0.25f,
            stemX + flagLen * 0.72f, topY + flagLen * 0.72f,
            stemX + flagLen * 0.22f, topY + flagLen
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawQuarterRest(center: Offset, height: Float, color: Color) {
    val halfH = height / 2f
    val w = height * 0.26f
    val path = Path().apply {
        moveTo(center.x - w * 0.4f, center.y - halfH)
        lineTo(center.x + w * 0.7f, center.y - halfH * 0.35f)
        lineTo(center.x - w * 0.55f, center.y + halfH * 0.08f)
        lineTo(center.x + w * 0.6f, center.y + halfH * 0.52f)
        quadraticTo(
            center.x - w * 0.45f, center.y + halfH * 0.65f,
            center.x + w * 0.1f, center.y + halfH
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawEighthRest(center: Offset, height: Float, color: Color) {
    val halfH = height / 2f
    val w = height * 0.36f
    drawCircle(
        color = color,
        radius = 2.5.dp.toPx(),
        center = Offset(center.x - w * 0.45f, center.y - halfH * 0.45f)
    )
    drawLine(
        color = color,
        start = Offset(center.x + w * 0.55f, center.y - halfH * 0.65f),
        end = Offset(center.x - w * 0.25f, center.y + halfH * 0.85f),
        strokeWidth = 2.0.dp.toPx(),
        cap = StrokeCap.Round
    )
    val curve = Path().apply {
        moveTo(center.x - w * 0.45f, center.y - halfH * 0.45f)
        quadraticTo(
            center.x + w * 0.1f, center.y - halfH * 0.15f,
            center.x + w * 0.55f, center.y - halfH * 0.65f
        )
    }
    drawPath(curve, color = color, style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawSixteenthRest(center: Offset, height: Float, color: Color) {
    val halfH = height / 2f
    val w = height * 0.36f
    drawLine(
        color = color,
        start = Offset(center.x + w * 0.58f, center.y - halfH * 0.72f),
        end = Offset(center.x - w * 0.32f, center.y + halfH * 0.88f),
        strokeWidth = 1.9.dp.toPx(),
        cap = StrokeCap.Round
    )
    val hooks = listOf(-0.48f, -0.02f)
    hooks.forEach { yMul ->
        val cx = center.x - w * 0.38f + (if (yMul > -0.1f) -1.5.dp.toPx() else 0f)
        val cy = center.y + halfH * yMul
        drawCircle(color = color, radius = 2.2.dp.toPx(), center = Offset(cx, cy))
        val curve = Path().apply {
            moveTo(cx, cy)
            quadraticTo(center.x + w * 0.1f, cy + 2.dp.toPx(), center.x + w * 0.55f, cy - 3.dp.toPx())
        }
        drawPath(curve, color = color, style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round))
    }
}
