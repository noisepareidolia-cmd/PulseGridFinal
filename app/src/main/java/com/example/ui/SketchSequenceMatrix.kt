package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SignalCellularAlt1Bar
import androidx.compose.material.icons.filled.SignalCellularAlt2Bar
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BarPattern
import com.example.model.BarSubdivision
import com.example.model.ComplexityLevel
import com.example.model.DrumVoice
import com.example.model.GrooveStyle
import com.example.model.PlaybackPosition
import com.example.model.RhythmSequence
import com.example.model.TimeSignature

@Composable
fun FourBarSequenceMatrix(
  sequence: RhythmSequence,
  language: AppLanguage,
  isPlaying: Boolean,
  playbackPosition: PlaybackPosition,
  loopedBarIndex: Int?,
  mutedVoices: Set<DrumVoice>,
  voiceVolumes: Map<DrumVoice, Float>,
  barStyles: List<GrooveStyle>,
  barComplexities: List<ComplexityLevel>,
  onSetBarTimeSignature: (barIndex: Int, TimeSignature) -> Unit,
  onSetBarSubdivision: (barIndex: Int, BarSubdivision) -> Unit,
  onSetBarStyle: (barIndex: Int, GrooveStyle) -> Unit,
  onSetBarComplexity: (barIndex: Int, ComplexityLevel) -> Unit,
  onRandomizeBar: (barIndex: Int) -> Unit,
  onRemoveBar: (barIndex: Int) -> Unit,
  onAddBar: () -> Unit,
  onToggleMuteVoice: (DrumVoice) -> Unit,
  onSetVoiceVolume: (DrumVoice, Float) -> Unit,
  onToggleStep: (barIndex: Int, stepIndex: Int, voice: DrumVoice) -> Unit,
) {
  val totalBars = sequence.bars.size

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    DrumMuteMixerStrip(
      mutedVoices = mutedVoices,
      voiceVolumes = voiceVolumes,
      onToggleMuteVoice = onToggleMuteVoice,
      onSetVoiceVolume = onSetVoiceVolume,
    )

    sequence.bars.forEach { bar ->
      val isBarActive = isPlaying && playbackPosition.barIndex == bar.barIndex
      val activeStep = if (isBarActive) playbackPosition.stepIndex else -1
      val isLoopedBar = loopedBarIndex == bar.barIndex
      val isDimmed = loopedBarIndex != null && !isLoopedBar
      val configuredStyle = barStyles.getOrElse(bar.barIndex) { bar.style }
      val configuredComplexity = barComplexities.getOrElse(bar.barIndex) { bar.complexity }

      BarPatternCard(
        bar = bar,
        configuredStyle = configuredStyle,
        configuredComplexity = configuredComplexity,
        language = language,
        canRemoveBar = totalBars > BarPattern.MIN_BARS,
        isBarActive = isBarActive,
        activeStep = activeStep,
        isLoopedBar = isLoopedBar,
        isDimmed = isDimmed,
        mutedVoices = mutedVoices,
        isFillBar = totalBars > 1 && bar.barIndex == totalBars - 1,
        onSelectTimeSignature = { meter -> onSetBarTimeSignature(bar.barIndex, meter) },
        onSelectSubdivision = { sub -> onSetBarSubdivision(bar.barIndex, sub) },
        onSelectStyle = { style -> onSetBarStyle(bar.barIndex, style) },
        onSelectComplexity = { complexity -> onSetBarComplexity(bar.barIndex, complexity) },
        onRandomizeBar = { onRandomizeBar(bar.barIndex) },
        onRemoveBar = { onRemoveBar(bar.barIndex) },
        onToggleMuteVoice = onToggleMuteVoice,
        onToggleStep = { stepIndex, voice -> onToggleStep(bar.barIndex, stepIndex, voice) },
      )
    }

    if (totalBars < BarPattern.MAX_BARS) {
      SketchCard(
        seed = 44 + totalBars,
        fillColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline,
        strokeWidth = 1.4.dp,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 42.dp)
            .clickable(onClick = onAddBar)
            .testTag("add_bar_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_add_bar, totalBars),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun DrumMuteMixerStrip(
  mutedVoices: Set<DrumVoice>,
  voiceVolumes: Map<DrumVoice, Float>,
  onToggleMuteVoice: (DrumVoice) -> Unit,
  onSetVoiceVolume: (DrumVoice, Float) -> Unit,
) {
  val voiceSpecs =
    listOf(
      DrumVoice.KICK to stringResource(R.string.voice_kick),
      DrumVoice.SNARE to stringResource(R.string.voice_snare),
      DrumVoice.HI_HAT to stringResource(R.string.voice_hat),
      DrumVoice.CRASH to stringResource(R.string.voice_crash),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    val singleRow = maxWidth >= 460.dp
    if (singleRow) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        voiceSpecs.forEachIndexed { idx, (voice, label) ->
          DrumVoiceMixerTile(
            voice = voice,
            label = label,
            seed = 10 + idx,
            isMuted = voice in mutedVoices,
            volume = (voiceVolumes[voice] ?: 1f).coerceIn(0f, 1f),
            onToggleMuteVoice = { onToggleMuteVoice(voice) },
            onSetVoiceVolume = { onSetVoiceVolume(voice, it) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        voiceSpecs.chunked(2).forEachIndexed { rowIdx, rowSpecs ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            rowSpecs.forEachIndexed { colIdx, (voice, label) ->
              val idx = rowIdx * 2 + colIdx
              DrumVoiceMixerTile(
                voice = voice,
                label = label,
                seed = 10 + idx,
                isMuted = voice in mutedVoices,
                volume = (voiceVolumes[voice] ?: 1f).coerceIn(0f, 1f),
                onToggleMuteVoice = { onToggleMuteVoice(voice) },
                onSetVoiceVolume = { onSetVoiceVolume(voice, it) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DrumVoiceMixerTile(
  voice: DrumVoice,
  label: String,
  seed: Int,
  isMuted: Boolean,
  volume: Float,
  onToggleMuteVoice: () -> Unit,
  onSetVoiceVolume: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val headerFill =
    if (isMuted) Color.Transparent
    else MaterialTheme.colorScheme.primary
  val headerContentColor =
    if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant
    else MaterialTheme.colorScheme.onPrimary

  Box(
    modifier =
      modifier.pencilFrame(
        borderColor = MaterialTheme.colorScheme.outline,
        fillColor = MaterialTheme.colorScheme.surface,
        strokeWidth = if (isMuted) 1.2.dp else 1.7.dp,
        seed = seed,
        doubleStroke = !isMuted,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 34.dp)
            .background(headerFill)
            .clickable(onClick = onToggleMuteVoice)
            .testTag("mute_voice_${voice.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector =
              if (isMuted) Icons.AutoMirrored.Filled.VolumeOff
              else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = stringResource(R.string.cd_toggle_mute_voice, label),
            tint = headerContentColor,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isMuted) FontWeight.Normal else FontWeight.Bold,
            color = headerContentColor,
            textDecoration = if (isMuted) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (isMuted) {
        SketchPencilDivider(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp))
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SketchVolumeKnob(
          value = volume,
          onValueChange = onSetVoiceVolume,
          contentDescription = stringResource(R.string.cd_voice_volume, label),
          seed = 190 + seed,
          enabled = !isMuted,
          knobSize = 40.dp,
          modifier = Modifier.testTag("volume_knob_${voice.name.lowercase()}"),
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
          text = "${(volume * 100).roundToInt()}%",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          fontWeight = FontWeight.Bold,
          color =
            if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          modifier =
            Modifier.widthIn(min = 28.dp)
              .testTag("volume_value_${voice.name.lowercase()}"),
        )
      }
    }
  }
}

@Composable
private fun BarPatternCard(
  bar: BarPattern,
  configuredStyle: GrooveStyle,
  configuredComplexity: ComplexityLevel,
  language: AppLanguage,
  canRemoveBar: Boolean,
  isBarActive: Boolean,
  activeStep: Int,
  isLoopedBar: Boolean,
  isDimmed: Boolean,
  mutedVoices: Set<DrumVoice>,
  isFillBar: Boolean,
  onSelectTimeSignature: (TimeSignature) -> Unit,
  onSelectSubdivision: (BarSubdivision) -> Unit,
  onSelectStyle: (GrooveStyle) -> Unit,
  onSelectComplexity: (ComplexityLevel) -> Unit,
  onRandomizeBar: () -> Unit,
  onRemoveBar: () -> Unit,
  onToggleMuteVoice: (DrumVoice) -> Unit,
  onToggleStep: (stepIndex: Int, voice: DrumVoice) -> Unit,
) {
  var meterMenuExpanded by remember { mutableStateOf(false) }
  var subMenuExpanded by remember { mutableStateOf(false) }
  var styleMenuExpanded by remember { mutableStateOf(false) }
  var complexityMenuExpanded by remember { mutableStateOf(false) }

  val cardBg =
    when {
      isLoopedBar || isBarActive -> MaterialTheme.colorScheme.surfaceContainerHigh
      else -> MaterialTheme.colorScheme.surface
    }
  val strokeWidth = if (isBarActive || isLoopedBar) 2.dp else 1.4.dp

  SketchCard(
    seed = 7 + bar.barIndex * 11,
    fillColor = cardBg,
    borderColor = MaterialTheme.colorScheme.outline,
    strokeWidth = strokeWidth,
    hatchFill = isLoopedBar,
    modifier =
      Modifier.fillMaxWidth()
        .alpha(if (isDimmed) 0.50f else 1f)
        .testTag("bar_card_${bar.barIndex + 1}"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = stringResource(R.string.bar_label, bar.barIndex + 1),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Box {
            Box(
              modifier =
                Modifier.heightIn(min = 28.dp)
                  .pencilFrame(
                    borderColor = MaterialTheme.colorScheme.outline,
                    fillColor = MaterialTheme.colorScheme.surface,
                    strokeWidth = 1.2.dp,
                    seed = 20 + bar.barIndex,
                    doubleStroke = false,
                  )
                  .clickable { meterMenuExpanded = true }
                  .testTag("bar_meter_button_${bar.barIndex + 1}"),
              contentAlignment = Alignment.Center,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
              ) {
                Text(
                  text = bar.timeSignature.label,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                  imageVector = Icons.Filled.ArrowDropDown,
                  contentDescription = stringResource(R.string.cd_select_meter, bar.barIndex + 1),
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(14.dp),
                )
              }
            }

            DropdownMenu(
              expanded = meterMenuExpanded,
              onDismissRequest = { meterMenuExpanded = false },
              modifier = Modifier.background(MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            ) {
              TimeSignature.entries.forEach { meter ->
                val beatsLabel =
                  if (language == AppLanguage.UKRAINIAN) "${meter.beats} дол."
                  else "${meter.beats} beats"
                DropdownMenuItem(
                  text = {
                    Text(
                      text = "${meter.label} ($beatsLabel)",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (meter == bar.timeSignature) FontWeight.Bold else FontWeight.Normal,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  },
                  onClick = {
                    meterMenuExpanded = false
                    onSelectTimeSignature(meter)
                  },
                )
              }
            }
          }

          Box {
            val isTuple = bar.subdivision != BarSubdivision.STRAIGHT
            Box(
              modifier =
                Modifier.heightIn(min = 28.dp)
                  .pencilFrame(
                    borderColor = MaterialTheme.colorScheme.outline,
                    fillColor =
                      if (isTuple) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surface,
                    strokeWidth = 1.2.dp,
                    seed = 25 + bar.barIndex,
                    doubleStroke = false,
                  )
                  .clickable { subMenuExpanded = true }
                  .testTag("bar_subdivision_button_${bar.barIndex + 1}"),
              contentAlignment = Alignment.Center,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
              ) {
                Text(
                  text = bar.subdivision.shortLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (isTuple) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                  imageVector = Icons.Filled.ArrowDropDown,
                  contentDescription = stringResource(R.string.cd_select_subdivision, bar.barIndex + 1),
                  tint =
                    if (isTuple) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(14.dp),
                )
              }
            }

            DropdownMenu(
              expanded = subMenuExpanded,
              onDismissRequest = { subMenuExpanded = false },
              modifier = Modifier.background(MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            ) {
              BarSubdivision.entries.forEach { sub ->
                DropdownMenuItem(
                  text = {
                    Text(
                      text = sub.label(language),
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (sub == bar.subdivision) FontWeight.Bold else FontWeight.Normal,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  },
                  onClick = {
                    subMenuExpanded = false
                    onSelectSubdivision(sub)
                  },
                )
              }
            }
          }

          if (isFillBar) {
            Text(
              text = stringResource(R.string.fill_tag),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
              color = MaterialTheme.colorScheme.onPrimary,
              modifier =
                Modifier.background(MaterialTheme.colorScheme.primary)
                  .padding(horizontal = 4.dp, vertical = 1.dp),
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(
            modifier =
              Modifier.heightIn(min = 28.dp)
                .pencilFrame(
                  borderColor = MaterialTheme.colorScheme.outline,
                  fillColor = MaterialTheme.colorScheme.surface,
                  strokeWidth = 1.2.dp,
                  seed = 31 + bar.barIndex,
                  doubleStroke = false,
                )
                .clickable(onClick = onRandomizeBar)
                .testTag("randomize_bar_button_${bar.barIndex + 1}"),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Shuffle,
                contentDescription = stringResource(R.string.cd_randomize_bar, bar.barIndex + 1),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.label_randomize_bar),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          if (canRemoveBar) {
            Box(
              modifier =
                Modifier.heightIn(min = 28.dp)
                  .pencilFrame(
                    borderColor = MaterialTheme.colorScheme.outline,
                    fillColor = MaterialTheme.colorScheme.surface,
                    strokeWidth = 1.2.dp,
                    seed = 41 + bar.barIndex,
                    doubleStroke = false,
                  )
                  .clickable(onClick = onRemoveBar)
                  .testTag("remove_bar_button_${bar.barIndex + 1}"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = stringResource(R.string.cd_remove_bar, bar.barIndex + 1),
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.weight(1f)) {
          val isAutoStyle = configuredStyle == GrooveStyle.AUTO_MIX
          val styleLabel =
            if (isAutoStyle) "${configuredStyle.label(language)} (${bar.style.label(language)})"
            else configuredStyle.label(language)
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 30.dp)
                .pencilFrame(
                  borderColor = MaterialTheme.colorScheme.outline,
                  fillColor = MaterialTheme.colorScheme.surface,
                  strokeWidth = 1.2.dp,
                  seed = 45 + bar.barIndex,
                  doubleStroke = false,
                )
                .clickable { styleMenuExpanded = true }
                .testTag("bar_style_button_${bar.barIndex + 1}"),
            contentAlignment = Alignment.CenterStart,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.MusicNote,
                  contentDescription = stringResource(R.string.cd_select_bar_style, bar.barIndex + 1),
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = styleLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
            }
          }

          DropdownMenu(
            expanded = styleMenuExpanded,
            onDismissRequest = { styleMenuExpanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
          ) {
            GrooveStyle.entries.forEach { styleOption ->
              DropdownMenuItem(
                text = {
                  Text(
                    text = styleOption.label(language),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (styleOption == configuredStyle) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                },
                onClick = {
                  styleMenuExpanded = false
                  onSelectStyle(styleOption)
                },
                modifier = Modifier.testTag("bar_${bar.barIndex + 1}_style_option_${styleOption.name.lowercase()}"),
              )
            }
          }
        }

        Box {
          val complexityLabel =
            if (configuredComplexity == ComplexityLevel.RANDOM) {
              "${configuredComplexity.label(language)} (${bar.complexity.label(language)})"
            } else {
              configuredComplexity.label(language)
            }
          Box(
            modifier =
              Modifier.heightIn(min = 30.dp)
                .pencilFrame(
                  borderColor = MaterialTheme.colorScheme.outline,
                  fillColor = MaterialTheme.colorScheme.surface,
                  strokeWidth = 1.2.dp,
                  seed = 50 + bar.barIndex,
                  doubleStroke = false,
                )
                .clickable { complexityMenuExpanded = true }
                .testTag("bar_complexity_button_${bar.barIndex + 1}"),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = complexityIcon(configuredComplexity),
                contentDescription = stringResource(R.string.cd_select_bar_complexity, bar.barIndex + 1),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = complexityLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp),
              )
            }
          }

          DropdownMenu(
            expanded = complexityMenuExpanded,
            onDismissRequest = { complexityMenuExpanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
          ) {
            ComplexityLevel.entries.forEach { level ->
              DropdownMenuItem(
                leadingIcon = {
                  Icon(
                    imageVector = complexityIcon(level),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                  )
                },
                text = {
                  Text(
                    text = level.label(language),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (level == configuredComplexity) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                },
                onClick = {
                  complexityMenuExpanded = false
                  onSelectComplexity(level)
                },
                modifier = Modifier.testTag("bar_${bar.barIndex + 1}_complexity_option_${level.name.lowercase()}"),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Spacer(modifier = Modifier.width(34.dp))
        val beatSpacing =
          when {
            bar.steps.size > 32 -> 1.dp
            bar.steps.size > 20 -> 2.dp
            else -> 4.dp
          }
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(beatSpacing),
        ) {
          val spb = bar.stepsPerBeat
          for (beat in 1..bar.timeSignature.beats) {
            val beatStart = (beat - 1) * spb
            val beatEnd = beat * spb
            val isCurrentBeat = activeStep in beatStart until beatEnd
            Text(
              text = "$beat",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp),
              fontWeight = if (isCurrentBeat) FontWeight.Bold else FontWeight.Normal,
              color =
                if (isCurrentBeat) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      VoiceStepRow(
        label = stringResource(R.string.voice_crash_short),
        voice = DrumVoice.CRASH,
        bar = bar,
        activeStep = activeStep,
        isMuted = DrumVoice.CRASH in mutedVoices,
        onToggleMuteVoice = { onToggleMuteVoice(DrumVoice.CRASH) },
        onToggleStep = onToggleStep,
      )
      VoiceStepRow(
        label = stringResource(R.string.voice_hat_short),
        voice = DrumVoice.HI_HAT,
        bar = bar,
        activeStep = activeStep,
        isMuted = DrumVoice.HI_HAT in mutedVoices,
        onToggleMuteVoice = { onToggleMuteVoice(DrumVoice.HI_HAT) },
        onToggleStep = onToggleStep,
      )
      VoiceStepRow(
        label = stringResource(R.string.voice_snare_short),
        voice = DrumVoice.SNARE,
        bar = bar,
        activeStep = activeStep,
        isMuted = DrumVoice.SNARE in mutedVoices,
        onToggleMuteVoice = { onToggleMuteVoice(DrumVoice.SNARE) },
        onToggleStep = onToggleStep,
      )
      VoiceStepRow(
        label = stringResource(R.string.voice_kick_short),
        voice = DrumVoice.KICK,
        bar = bar,
        activeStep = activeStep,
        isMuted = DrumVoice.KICK in mutedVoices,
        onToggleMuteVoice = { onToggleMuteVoice(DrumVoice.KICK) },
        onToggleStep = onToggleStep,
      )
    }
  }
}

@Composable
private fun VoiceStepRow(
  label: String,
  voice: DrumVoice,
  bar: BarPattern,
  activeStep: Int,
  isMuted: Boolean,
  onToggleMuteVoice: () -> Unit,
  onToggleStep: (stepIndex: Int, voice: DrumVoice) -> Unit,
) {
  val meter = bar.timeSignature
  val spb = bar.stepsPerBeat
  val beatSpacing =
    when {
      bar.steps.size > 32 -> 1.dp
      bar.steps.size > 20 -> 2.dp
      else -> 4.dp
    }
  val subSpacing =
    when {
      bar.steps.size > 32 -> 0.5.dp
      bar.steps.size > 20 -> 1.dp
      else -> 2.dp
    }

  Row(
    modifier = Modifier.fillMaxWidth().alpha(if (isMuted) 0.35f else 1f),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      textDecoration = if (isMuted) TextDecoration.LineThrough else TextDecoration.None,
      modifier =
        Modifier.width(34.dp)
          .clip(MaterialTheme.shapes.small)
          .clickable(onClick = onToggleMuteVoice)
          .padding(vertical = 1.dp),
    )

    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(beatSpacing),
    ) {
      for (beat in 0 until meter.beats) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(subSpacing),
        ) {
          for (sub in 0 until spb) {
            val stepIdx = beat * spb + sub
            val isHit = voice in bar.steps[stepIdx]
            val isPlayhead = stepIdx == activeStep
            val isBeatStart = sub == 0

            SketchStepPad(
              voice = voice,
              isHit = isHit,
              isPlayhead = isPlayhead,
              isBeatStart = isBeatStart,
              onClick = { onToggleStep(stepIdx, voice) },
              modifier =
                Modifier.weight(1f)
                  .height(17.dp)
                  .testTag("step_${bar.barIndex}_${voice.name.lowercase()}_$stepIdx"),
            )
          }
        }
      }
    }
  }
}

private fun complexityIcon(complexity: ComplexityLevel): ImageVector =
  when (complexity) {
    ComplexityLevel.SIMPLE -> Icons.Filled.SignalCellularAlt1Bar
    ComplexityLevel.MODERATE -> Icons.Filled.SignalCellularAlt2Bar
    ComplexityLevel.COMPLEX -> Icons.Filled.SignalCellularAlt
    ComplexityLevel.RANDOM -> Icons.Filled.AutoAwesome
  }

