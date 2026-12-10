package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.DictationDifficulty
import com.example.model.RhythmPatternCatalog
import com.example.model.RhythmSymbol
import com.example.model.RhythmTimeSignature
import com.example.ui.AppStrings
import com.example.ui.GuitarModesUiState
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkPanel
import com.example.ui.components.InkToggleButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RhythmMeasureCanvas
import com.example.ui.components.RhythmSymbolIcon
import com.example.ui.components.notebookPaperLines
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkAccentTeal
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PaperSurfaceLow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictationScreen(
    uiState: GuitarModesUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTimeSignature: (RhythmTimeSignature) -> Unit,
    onSelectDifficulty: (DictationDifficulty) -> Unit,
    onToggleMetronome: () -> Unit,
    onPlayExercise: () -> Unit,
    onPlayUserPattern: () -> Unit,
    onAddSymbol: (RhythmSymbol) -> Unit,
    onRemoveSymbolAt: (Int) -> Unit,
    onUndoSymbol: () -> Unit,
    onClearDrawing: () -> Unit,
    onCheckDrawing: () -> Unit,
    onRevealAnswer: () -> Unit,
    onChangeExercise: () -> Unit,
    onNextExercise: () -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val exercise = uiState.dictationExercise
    val activeTimeSig = exercise?.timeSignature ?: uiState.dictationTimeSignature
    val palette = RhythmPatternCatalog.paletteForDifficulty(uiState.dictationDifficulty, activeTimeSig)
    val isLocked = exercise != null && (exercise.isChecked || exercise.isRevealed)

    val itemCorrectness: List<Boolean>? = if (exercise != null && exercise.isChecked) {
        if (exercise.isCorrect) {
            List(exercise.userPattern.size) { true }
        } else {
            val targetOnsets = buildOnsetSet(exercise.pattern)
            var cursor = 0.0
            exercise.userPattern.map { sym ->
                val match = targetOnsets.any { (onset, targetSym) ->
                    kotlin.math.abs(onset - cursor) < 0.01 && targetSym == sym
                }
                cursor += sym.beats
                match
            }
        }
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground)
            .notebookPaperLines()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .border(2.dp, InkBlack, CircleShape)
                                .background(PaperSurface, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.dictationTitle(lang),
                                fontFamily = CaveatFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 27.sp,
                                color = InkBlack,
                                maxLines = 2
                            )
                            Text(
                                text = AppStrings.dictationSubtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    LanguageTogglePill(
                        language = lang,
                        onSelectLanguage = onSelectLanguage
                    )
                }
            }

            // Time Signature Selector (4/4, 3/4, 2/4, 6/8, 5/4)
            item {
                val activeTs = uiState.dictationTimeSignature
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.timeSignatureLabel(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkBlack
                        )
                        Text(
                            text = activeTs.subtitle(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RhythmTimeSignature.entries.forEach { ts ->
                            InkToggleButton(
                                selected = activeTs == ts,
                                onClick = { onSelectTimeSignature(ts) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dictation_ts_${ts.name}")
                            ) {
                                Text(
                                    text = ts.label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Difficulty Selector + Tier Details
            item {
                val activeDiff = uiState.dictationDifficulty
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DictationDifficulty.entries.forEach { diff ->
                            InkToggleButton(
                                selected = activeDiff == diff,
                                onClick = { onSelectDifficulty(diff) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dictation_diff_${diff.name}")
                            ) {
                                Text(
                                    text = diff.title(lang),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, InkBlack.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                            .background(PaperSurfaceLow, RoundedCornerShape(3.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = AppStrings.difficultyMetaLabel(
                                l = lang,
                                level = activeDiff.level,
                                total = DictationDifficulty.entries.size,
                                pts = activeDiff.basePoints,
                                subtitle = activeDiff.subtitle(lang)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkBlack,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Scoreboard + Reset
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatTile(
                        label = AppStrings.scoreLabel(lang),
                        value = uiState.dictationScore.toString(),
                        accent = InkBlack,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = AppStrings.streakLabel(lang),
                        value = uiState.dictationStreak.toString(),
                        accent = InkAccentTeal,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = AppStrings.bestLabel(lang),
                        value = uiState.dictationHighScore.toString(),
                        accent = InkAccentRed,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(3.dp),
                        color = PaperSurface,
                        border = BorderStroke(1.4.dp, InkBlack),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(3.dp))
                            .clickable(onClick = onResetStats)
                            .testTag("dictation_reset_button")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = AppStrings.reset(lang), tint = InkBlack, modifier = Modifier.size(18.dp))
                            Text(AppStrings.reset(lang), fontSize = 10.sp, color = InkMuted)
                        }
                    }
                }
            }

            if (exercise != null) {
                // Exercise Audio Deck (Hear Exercise + Metronome toggle + Reveal / Change Task)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InkActionButton(
                                onClick = onPlayExercise,
                                filled = true,
                                modifier = Modifier
                                    .weight(1.45f)
                                    .testTag("dictation_hear_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlayingDictationExercise) Icons.Rounded.Stop else Icons.Rounded.Hearing,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isPlayingDictationExercise) AppStrings.stop(lang) else AppStrings.hearExercise(lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            InkToggleButton(
                                selected = uiState.dictationMetronomeEnabled,
                                onClick = onToggleMetronome,
                                modifier = Modifier
                                    .weight(0.85f)
                                    .testTag("dictation_metronome_toggle")
                            ) {
                                Icon(
                                    imageVector = if (uiState.dictationMetronomeEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = AppStrings.dictationMetronomeLabel(lang),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.dictationMetronomeLabel(lang),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!exercise.isChecked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InkToggleButton(
                                    selected = exercise.isRevealed,
                                    onClick = { if (!exercise.isRevealed) onRevealAnswer() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dictation_reveal_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = AppStrings.revealPattern(lang),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = AppStrings.revealPattern(lang),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                InkToggleButton(
                                    selected = false,
                                    onClick = onChangeExercise,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dictation_change_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = AppStrings.changeExercise(lang),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = AppStrings.changeExercise(lang),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Your Rhythmic Drawing Staff
                item {
                    InkPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = AppStrings.yourDrawingTitle(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                                Box(
                                    modifier = Modifier
                                        .border(
                                            1.3.dp,
                                            if (exercise.isMeasureComplete) InkAccentTeal else InkBlack,
                                            RoundedCornerShape(3.dp)
                                        )
                                        .background(
                                            if (exercise.isMeasureComplete) InkAccentTeal.copy(alpha = 0.14f) else PaperSurface,
                                            RoundedCornerShape(3.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (activeTimeSig == RhythmTimeSignature.SIX_EIGHT) {
                                            AppStrings.eighthBeatsCounter(lang, formatBeats(exercise.usedBeats * 2))
                                        } else {
                                            AppStrings.beatsCounter(
                                                lang,
                                                formatBeats(exercise.usedBeats),
                                                activeTimeSig.topNumber.toString()
                                            )
                                        },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (exercise.isMeasureComplete) InkAccentTeal else InkBlack
                                    )
                                }
                            }

                            RhythmMeasureCanvas(
                                pattern = exercise.userPattern,
                                timeSignature = activeTimeSig,
                                activeSymbolIndex = uiState.dictationUserActiveIndex,
                                activeBeatPulse = if (uiState.isPlayingUserRhythm) uiState.dictationBeatPulse else null,
                                itemCorrectness = itemCorrectness,
                                placeholderHint = AppStrings.drawingPlaceholder(lang),
                                onRemoveItemAt = if (!isLocked) onRemoveSymbolAt else null
                            )

                            if (exercise.userPattern.isNotEmpty() && !isLocked) {
                                Text(
                                    text = AppStrings.tapNoteToDeleteHint(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }

                            // Listen Mine / Undo / Clear
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                InkToggleButton(
                                    selected = uiState.isPlayingUserRhythm,
                                    onClick = { if (exercise.userPattern.isNotEmpty()) onPlayUserPattern() },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .alpha(if (exercise.userPattern.isEmpty()) 0.45f else 1f)
                                        .testTag("dictation_play_mine")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPlayingUserRhythm) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (uiState.isPlayingUserRhythm) AppStrings.stop(lang) else AppStrings.listenMine(lang),
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }

                                InkToggleButton(
                                    selected = false,
                                    onClick = { if (!isLocked && exercise.userPattern.isNotEmpty()) onUndoSymbol() },
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .alpha(if (isLocked || exercise.userPattern.isEmpty()) 0.45f else 1f)
                                        .testTag("dictation_undo")
                                ) {
                                    Icon(Icons.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.undo(lang), fontSize = 11.5.sp, maxLines = 1)
                                }

                                InkToggleButton(
                                    selected = false,
                                    onClick = { if (!isLocked && exercise.userPattern.isNotEmpty()) onClearDrawing() },
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .alpha(if (isLocked || exercise.userPattern.isEmpty()) 0.45f else 1f)
                                        .testTag("dictation_clear")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.clear(lang), fontSize = 11.5.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Drawing Palette (only before checked or revealed)
                if (!isLocked) {
                    item {
                        InkPanel(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = AppStrings.chooseDurationsLabel(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkBlack
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    palette.forEach { sym ->
                                        val fits = sym.beats <= exercise.remainingBeats + 0.01
                                        Surface(
                                            shape = RoundedCornerShape(3.dp),
                                            color = PaperSurface,
                                            border = BorderStroke(1.4.dp, if (fits) InkBlack else InkBlack.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .width(96.dp)
                                                .alpha(if (fits) 1f else 0.36f)
                                                .clip(RoundedCornerShape(3.dp))
                                                .clickable(enabled = fits) { onAddSymbol(sym) }
                                                .testTag("dictation_add_${sym.name}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                RhythmSymbolIcon(
                                                    symbol = sym,
                                                    inkColor = InkBlack,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                                Text(
                                                    text = sym.title(lang),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = InkBlack,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = formatBeatTag(sym, activeTimeSig),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 9.5.sp,
                                                    color = InkAccentRed
                                                )
                                            }
                                        }
                                    }
                                }

                                if (exercise.isMeasureComplete) {
                                    InkActionButton(
                                        onClick = onCheckDrawing,
                                        filled = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dictation_check_button")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(AppStrings.checkAnswer(lang), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }
                } else if (exercise.isRevealed && !exercise.isChecked) {
                    // Revealed Correct Rhythm Panel
                    item {
                        InkPanel(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = InkBlack
                                    )
                                    Text(
                                        text = AppStrings.revealedFeedback(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkBlack
                                    )
                                }

                                RhythmMeasureCanvas(
                                    pattern = exercise.pattern,
                                    timeSignature = activeTimeSig,
                                    activeSymbolIndex = uiState.dictationTargetActiveIndex,
                                    activeBeatPulse = if (uiState.isPlayingDictationExercise) uiState.dictationBeatPulse else null
                                )

                                Text(
                                    text = exercise.pattern.joinToString(" • ") { it.title(lang) },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )

                                InkActionButton(
                                    onClick = onNextExercise,
                                    filled = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dictation_next_button")
                                ) {
                                    Text(AppStrings.nextExercise(lang), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else {
                    // Checked Feedback + Correct Rhythm Reveal + Next Exercise
                    item {
                        InkPanel(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (exercise.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = if (exercise.isCorrect) InkAccentTeal else InkAccentRed
                                    )
                                    Text(
                                        text = if (exercise.isCorrect) AppStrings.correctFeedback(lang) else AppStrings.incorrectFeedback(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (exercise.isCorrect) InkAccentTeal else InkAccentRed
                                    )
                                }

                                if (!exercise.isCorrect) {
                                    Text(
                                        text = AppStrings.correctRhythmTitle(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkBlack
                                    )
                                    RhythmMeasureCanvas(
                                        pattern = exercise.pattern,
                                        timeSignature = activeTimeSig,
                                        activeSymbolIndex = uiState.dictationTargetActiveIndex,
                                        activeBeatPulse = if (uiState.isPlayingDictationExercise) uiState.dictationBeatPulse else null
                                    )
                                    Text(
                                        text = exercise.pattern.joinToString(" • ") { it.title(lang) },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                }

                                InkActionButton(
                                    onClick = onNextExercise,
                                    filled = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dictation_next_button")
                                ) {
                                    Text(AppStrings.nextExercise(lang), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    InkPanel(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = CaveatFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                maxLines = 1
            )
        }
    }
}

private fun buildOnsetSet(pattern: List<RhythmSymbol>): List<Pair<Double, RhythmSymbol>> {
    var cursor = 0.0
    return pattern.map { sym ->
        val pair = cursor to sym
        cursor += sym.beats
        pair
    }
}

private fun formatBeats(beats: Double): String {
    val rounded = kotlin.math.round(beats * 100) / 100.0
    return when {
        kotlin.math.abs(rounded - rounded.toInt()) < 0.01 -> rounded.toInt().toString()
        kotlin.math.abs(rounded * 10 - (rounded * 10).toInt()) < 0.01 -> String.format("%.1f", rounded)
        else -> String.format("%.2f", rounded)
    }
}

private fun formatBeatTag(sym: RhythmSymbol, timeSignature: RhythmTimeSignature): String {
    if (timeSignature == RhythmTimeSignature.SIX_EIGHT) {
        return when (sym) {
            RhythmSymbol.DOTTED_HALF -> "6 ♪"
            RhythmSymbol.DOTTED_QUARTER -> "3 ♪"
            RhythmSymbol.QUARTER -> "2 ♪"
            RhythmSymbol.DOTTED_EIGHTH -> "1.5 ♪"
            RhythmSymbol.EIGHTH -> "1 ♪"
            RhythmSymbol.SIXTEENTH -> "1/2 ♪"
            RhythmSymbol.QUARTER_REST -> "2 ♪ (rest)"
            RhythmSymbol.EIGHTH_REST -> "1 ♪ (rest)"
            else -> formatBeats(sym.beats * 2) + " ♪"
        }
    }
    return when (sym) {
        RhythmSymbol.WHOLE -> "4"
        RhythmSymbol.DOTTED_HALF -> "3"
        RhythmSymbol.HALF -> "2"
        RhythmSymbol.DOTTED_QUARTER -> "1.5"
        RhythmSymbol.QUARTER -> "1"
        RhythmSymbol.DOTTED_EIGHTH -> "3/4"
        RhythmSymbol.EIGHTH -> "1/2"
        RhythmSymbol.SIXTEENTH -> "1/4"
        RhythmSymbol.THIRTY_SECOND -> "1/8"
        RhythmSymbol.TRIPLET_GROUP -> "3×1/3"
        RhythmSymbol.QUARTER_TRIPLET -> "3×2/3"
        RhythmSymbol.QUINTUPLET_GROUP -> "5×1/5"
        RhythmSymbol.SEXTOLET_GROUP -> "6×1/6"
        RhythmSymbol.SEPTUPLET_GROUP -> "7×1/7"
        RhythmSymbol.SYNCOPATION_EIGHTH -> "1/2+1+1/2"
        RhythmSymbol.WHOLE_REST -> "4 (rest)"
        RhythmSymbol.HALF_REST -> "2 (rest)"
        RhythmSymbol.QUARTER_REST -> "1 (rest)"
        RhythmSymbol.EIGHTH_REST -> "1/2 (rest)"
        RhythmSymbol.SIXTEENTH_REST -> "1/4 (rest)"
    }
}
