package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.DrumVoice
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws subtle notebook-paper ruled horizontal lines and a vertical pencil margin line.
 */
fun Modifier.sketchPaperBackground(
  paperColor: Color,
  lineColor: Color,
): Modifier = this.drawBehind {
  drawRect(color = paperColor)
  val stepY = 26.dp.toPx()
  var y = stepY
  while (y < size.height) {
    drawLine(
      color = lineColor.copy(alpha = 0.28f),
      start = Offset(0f, y),
      end = Offset(size.width, y),
      strokeWidth = 0.8.dp.toPx(),
    )
    y += stepY
  }
  val marginX = 20.dp.toPx()
  drawLine(
    color = lineColor.copy(alpha = 0.35f),
    start = Offset(marginX, 0f),
    end = Offset(marginX, size.height),
    strokeWidth = 1.dp.toPx(),
  )
}

/**
 * Draws an organic double-stroked graphite pencil frame with slight hand-drawn corner overshoots.
 */
fun Modifier.pencilFrame(
  borderColor: Color,
  fillColor: Color = Color.Transparent,
  strokeWidth: Dp = 1.6.dp,
  seed: Int = 1,
  doubleStroke: Boolean = true,
  hatchFill: Boolean = false,
): Modifier = this.drawBehind {
  val w = size.width
  val h = size.height
  if (w <= 0f || h <= 0f) return@drawBehind

  if (fillColor != Color.Transparent) {
    drawRect(color = fillColor)
  }

  if (hatchFill) {
    drawDiagonalHatch(color = borderColor.copy(alpha = 0.14f), spacingPx = 7.dp.toPx(), strokePx = 1.dp.toPx())
  }

  val baseStroke = strokeWidth.toPx()
  val jitterA = ((seed * 37) % 5 - 2) * 0.65f
  val jitterB = ((seed * 53) % 5 - 2) * 0.65f
  val overshoot = 2.5.dp.toPx()

  val primaryPath =
    Path().apply {
      moveTo(-overshoot * 0.4f, 1.5f + jitterA)
      lineTo(w * 0.5f, 0.5f - jitterB * 0.5f)
      lineTo(w + overshoot * 0.5f, 1.2f - jitterA)

      moveTo(w - 1.2f + jitterB, -overshoot * 0.3f)
      lineTo(w - 0.5f - jitterA * 0.5f, h * 0.5f)
      lineTo(w - 1.5f - jitterB, h + overshoot * 0.4f)

      moveTo(w + overshoot * 0.3f, h - 1.2f + jitterA)
      lineTo(w * 0.5f, h - 0.4f + jitterB * 0.5f)
      lineTo(-overshoot * 0.5f, h - 1.4f - jitterA)

      moveTo(1.2f - jitterA, h + overshoot * 0.3f)
      lineTo(0.6f + jitterB * 0.5f, h * 0.5f)
      lineTo(1.4f + jitterA, -overshoot * 0.4f)
    }

  drawPath(
    path = primaryPath,
    color = borderColor,
    style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  if (doubleStroke) {
    val secondaryPath =
      Path().apply {
        moveTo(1f, 2.5f - jitterB * 0.6f)
        lineTo(w - 1f, 1.8f + jitterA * 0.6f)
        lineTo(w - 2.2f, h - 1.5f)
        lineTo(2.0f, h - 2.2f + jitterB * 0.6f)
        close()
      }
    drawPath(
      path = secondaryPath,
      color = borderColor.copy(alpha = 0.42f),
      style = Stroke(width = (baseStroke * 0.55f).coerceAtLeast(0.8f), cap = StrokeCap.Round),
    )
  }
}

private fun DrawScope.drawDiagonalHatch(
  color: Color,
  spacingPx: Float,
  strokePx: Float,
) {
  val maxDim = size.width + size.height
  var d = -size.height
  while (d < maxDim) {
    drawLine(
      color = color,
      start = Offset(d, 0f),
      end = Offset(d + size.height, size.height),
      strokeWidth = strokePx,
      cap = StrokeCap.Round,
    )
    d += spacingPx
  }
}

@Composable
fun SketchCard(
  modifier: Modifier = Modifier,
  seed: Int = 1,
  fillColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = MaterialTheme.colorScheme.outline,
  strokeWidth: Dp = 1.6.dp,
  hatchFill: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier.pencilFrame(
        borderColor = borderColor,
        fillColor = fillColor,
        strokeWidth = strokeWidth,
        seed = seed,
        doubleStroke = true,
        hatchFill = hatchFill,
      ),
    content = content,
  )
}

/**
 * Monochrome hand-drawn step pad using distinct pencil textures per drum voice:
 * - KICK: solid dark graphite block
 * - SNARE: dense cross-hatched pencil block
 * - HI_HAT: single-hatched + hand-drawn X mark
 */
@Composable
fun SketchStepPad(
  voice: DrumVoice,
  isHit: Boolean,
  isPlayhead: Boolean,
  isBeatStart: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ink = MaterialTheme.colorScheme.outline
  val faintInk = MaterialTheme.colorScheme.outlineVariant
  val paper = MaterialTheme.colorScheme.surface
  val shaded = MaterialTheme.colorScheme.surfaceContainerHigh

  Box(
    modifier =
      modifier
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      if (isHit) {
        when (voice) {
          DrumVoice.KICK -> {
            drawRect(color = ink)
            if (isPlayhead) {
              drawRect(
                color = paper,
                topLeft = Offset(3f, 3f),
                size = androidx.compose.ui.geometry.Size((w - 6f).coerceAtLeast(1f), (h - 6f).coerceAtLeast(1f)),
                style = Stroke(width = 1.8.dp.toPx()),
              )
            }
          }
          DrumVoice.SNARE -> {
            drawRect(color = shaded)
            val step = 4.5.dp.toPx()
            var x = -h
            while (x < w + h) {
              drawLine(
                color = ink,
                start = Offset(x, 0f),
                end = Offset(x + h, h),
                strokeWidth = 1.2.dp.toPx(),
              )
              drawLine(
                color = ink.copy(alpha = 0.78f),
                start = Offset(x + h, 0f),
                end = Offset(x, h),
                strokeWidth = 1.1.dp.toPx(),
              )
              x += step
            }
          }
          DrumVoice.HI_HAT -> {
            drawRect(color = paper)
            val step = 5.dp.toPx()
            var x = -h
            while (x < w + h) {
              drawLine(
                color = ink.copy(alpha = 0.55f),
                start = Offset(x, h),
                end = Offset(x + h, 0f),
                strokeWidth = 1.dp.toPx(),
              )
              x += step
            }
            val pad = 4.dp.toPx()
            drawLine(
              color = ink,
              start = Offset(pad, pad),
              end = Offset(w - pad, h - pad),
              strokeWidth = 1.7.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = ink,
              start = Offset(w - pad, pad),
              end = Offset(pad, h - pad),
              strokeWidth = 1.7.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          DrumVoice.CRASH -> {
            drawRect(color = shaded)
            val cx = w / 2f
            val cy = h / 2f
            val r = (minOf(w, h) / 2f - 2.2.dp.toPx()).coerceAtLeast(2f)
            drawCircle(
              color = ink,
              radius = r,
              center = Offset(cx, cy),
              style = Stroke(width = 1.3.dp.toPx()),
            )
            drawLine(
              color = ink,
              start = Offset(cx - r * 0.85f, cy),
              end = Offset(cx + r * 0.85f, cy),
              strokeWidth = 1.4.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = ink,
              start = Offset(cx, cy - r * 0.85f),
              end = Offset(cx, cy + r * 0.85f),
              strokeWidth = 1.4.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
      } else {
        drawRect(color = if (isPlayhead) shaded else paper.copy(alpha = 0.75f))
      }

      val borderStroke =
        when {
          isPlayhead -> 2.4.dp.toPx()
          isHit -> 1.6.dp.toPx()
          isBeatStart -> 1.3.dp.toPx()
          else -> 0.9.dp.toPx()
        }
      val borderCol =
        when {
          isPlayhead || isHit -> ink
          isBeatStart -> ink.copy(alpha = 0.65f)
          else -> faintInk
        }

      drawRect(
        color = borderCol,
        style = Stroke(width = borderStroke),
      )
    }
  }
}

@Composable
fun SketchPencilDivider(modifier: Modifier = Modifier) {
  val ink = MaterialTheme.colorScheme.outlineVariant
  Canvas(modifier = modifier.padding(vertical = 2.dp)) {
    drawLine(
      color = ink,
      start = Offset(0f, size.height / 2f),
      end = Offset(size.width, size.height / 2f + 0.8f),
      strokeWidth = 1.2.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

/**
 * Hand-drawn monochrome rotary volume knob with 270-degree travel, radiating pencil ticks,
 * active arc indicator, and vertical/horizontal drag + double-tap reset to 100%.
 */
@Composable
fun SketchVolumeKnob(
  value: Float,
  onValueChange: (Float) -> Unit,
  contentDescription: String,
  modifier: Modifier = Modifier,
  seed: Int = 1,
  enabled: Boolean = true,
  knobSize: Dp = 42.dp,
) {
  val clampedValue = value.coerceIn(0f, 1f)
  val latestValue by rememberUpdatedState(clampedValue)
  val latestOnValueChange by rememberUpdatedState(onValueChange)
  val dragRangePx = with(LocalDensity.current) { 120.dp.toPx() }

  val ink = MaterialTheme.colorScheme.outline
  val faintInk = MaterialTheme.colorScheme.outlineVariant
  val paper = MaterialTheme.colorScheme.surface
  val shaded = MaterialTheme.colorScheme.surfaceContainerHigh

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(knobSize.coerceAtLeast(48.dp))
        .alpha(if (enabled) 1f else 0.45f)
        .semantics {
          this.contentDescription = contentDescription
          progressBarRangeInfo = ProgressBarRangeInfo(current = clampedValue, range = 0f..1f)
          setProgress { target ->
            latestOnValueChange(target.coerceIn(0f, 1f))
            true
          }
        }
        .pointerInput(Unit) {
          var dragAccumulator = 0f
          detectDragGestures(
            onDragStart = { dragAccumulator = latestValue },
            onDrag = { change, dragAmount ->
              change.consume()
              val delta = (-dragAmount.y + dragAmount.x * 0.65f) / dragRangePx
              dragAccumulator = (dragAccumulator + delta).coerceIn(0f, 1f)
              latestOnValueChange(dragAccumulator)
            },
          )
        }
        .pointerInput(Unit) {
          detectTapGestures(
            onDoubleTap = { latestOnValueChange(1f) },
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(knobSize)) {
      val w = size.width
      val h = size.height
      val center = Offset(w / 2f, h / 2f)
      val outerRadius = (minOf(w, h) / 2f) - 2.dp.toPx()
      val arcRadius = outerRadius - 3.dp.toPx()
      val dialRadius = arcRadius - 4.dp.toPx()

      val startAngleDeg = 135f
      val sweepMaxDeg = 270f
      val tickCount = 9

      for (i in 0 until tickCount) {
        val frac = i / (tickCount - 1).toFloat()
        val angleRad = (startAngleDeg + sweepMaxDeg * frac) * (PI / 180.0)
        val isMajor = i == 0 || i == 4 || i == tickCount - 1
        val tickInner = outerRadius - (if (isMajor) 3.2.dp.toPx() else 2.0.dp.toPx())
        val tickOuter = outerRadius + (if (isMajor) 0.8.dp.toPx() else 0f)
        val isLit = frac <= clampedValue + 0.02f
        drawLine(
          color = if (isLit) ink else faintInk,
          start =
            Offset(
              x = center.x + (cos(angleRad) * tickInner).toFloat(),
              y = center.y + (sin(angleRad) * tickInner).toFloat(),
            ),
          end =
            Offset(
              x = center.x + (cos(angleRad) * tickOuter).toFloat(),
              y = center.y + (sin(angleRad) * tickOuter).toFloat(),
            ),
          strokeWidth = if (isMajor) 1.4.dp.toPx() else 1.0.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Background track arc
      val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
      val arcDiameter = arcRadius * 2f
      drawArc(
        color = faintInk,
        startAngle = startAngleDeg,
        sweepAngle = sweepMaxDeg,
        useCenter = false,
        topLeft = arcTopLeft,
        size = Size(arcDiameter, arcDiameter),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
      )

      // Active volume arc
      if (clampedValue > 0.005f) {
        drawArc(
          color = ink,
          startAngle = startAngleDeg,
          sweepAngle = sweepMaxDeg * clampedValue,
          useCenter = false,
          topLeft = arcTopLeft,
          size = Size(arcDiameter, arcDiameter),
          style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      // Inner knob cap
      drawCircle(
        color = if (enabled) shaded else paper,
        radius = dialRadius,
        center = center,
      )

      // Hand-drawn double graphite outline on the knob cap
      val jitter = ((seed * 29) % 3 - 1) * 0.4f
      drawCircle(
        color = ink,
        radius = dialRadius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx()),
      )
      drawCircle(
        color = ink.copy(alpha = 0.35f),
        radius = (dialRadius - 1.1.dp.toPx()).coerceAtLeast(2f),
        center = Offset(center.x + jitter, center.y - jitter),
        style = Stroke(width = 0.8.dp.toPx()),
      )

      // Pointer needle
      val pointerRad = (startAngleDeg + sweepMaxDeg * clampedValue) * (PI / 180.0)
      val needleStart = dialRadius * 0.22f
      val needleEnd = dialRadius * 0.84f
      drawLine(
        color = ink,
        start =
          Offset(
            x = center.x + (cos(pointerRad) * needleStart).toFloat(),
            y = center.y + (sin(pointerRad) * needleStart).toFloat(),
          ),
        end =
          Offset(
            x = center.x + (cos(pointerRad) * needleEnd).toFloat(),
            y = center.y + (sin(pointerRad) * needleEnd).toFloat(),
          ),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = ink,
        radius = 1.6.dp.toPx(),
        center = center,
      )
    }
  }
}
