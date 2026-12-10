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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuitarModeCatalog
import com.example.model.AppLanguage
import com.example.model.ModeFamily
import com.example.model.NoteName
import com.example.model.TabPositionType
import com.example.theory.TablatureGenerator
import com.example.ui.AppStrings
import com.example.ui.GuitarModesUiState
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkPanel
import com.example.ui.components.InkToggleButton
import com.example.ui.components.InteractiveFretboardView
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.TablatureView
import com.example.ui.components.inkHatchFill
import com.example.ui.components.notebookPaperLines
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PaperSurfaceLow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainTabScreen(
    uiState: GuitarModesUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectMode: (String) -> Unit,
    onSelectRoot: (NoteName) -> Unit,
    onSelectPosition: (TabPositionType) -> Unit,
    onToggleShowDegrees: () -> Unit,
    onTogglePlayback: () -> Unit,
    onBpmChange: (Int) -> Unit,
    onTapTempo: () -> Unit,
    onPlaySingleNote: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleMastered: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val activeMode = uiState.activeMode
    val modeIndex = remember(activeMode.id) {
        GuitarModeCatalog.allModes.indexOfFirst { it.id == activeMode.id }.coerceAtLeast(0) + 1
    }
    val isPlayingThis = uiState.isPlayingScale && uiState.activePlayingModeId == activeMode.id
    val activeStep = if (isPlayingThis) uiState.activeStepIndex else null

    val tabNotes = remember(
        activeMode.id,
        uiState.selectedRoot.pitchClass,
        uiState.selectedPosition,
        uiState.includeDescending
    ) {
        TablatureGenerator.generateTab(
            mode = activeMode,
            root = uiState.selectedRoot,
            position = uiState.selectedPosition,
            includeDescending = uiState.includeDescending
        )
    }

    val familyModes = remember(activeMode.family) {
        GuitarModeCatalog.allModes.filter { it.family == activeMode.family }
    }

    var showModePickerSheet by remember { mutableStateOf(false) }
    var showRootPickerSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. PulseGrid-style Notebook Top Header with title & compact UA/EN toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                                text = "Harmonic scales",
                                fontFamily = CaveatFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp,
                                lineHeight = 23.sp,
                                color = InkBlack,
                                maxLines = 2
                            )
                            Text(
                                text = "${uiState.selectedRoot.shortLabel} • ${activeMode.family.shortTitle(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LanguageTogglePill(
                            language = lang,
                            onSelectLanguage = onSelectLanguage,
                            modifier = Modifier.testTag("language_toggle_pill")
                        )
                        Box(
                            modifier = Modifier
                                .border(1.4.dp, InkBlack, RoundedCornerShape(3.dp))
                                .background(PaperSurface, RoundedCornerShape(3.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = AppStrings.modeBadge(lang, modeIndex),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            // 2. PulseGrid-style Transport & Tempo Control Deck
            item {
                InkPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${uiState.bpm}",
                                fontFamily = CaveatFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = InkBlack
                            )
                            Text(
                                text = "BPM",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )

                            Slider(
                                value = uiState.bpm.toFloat(),
                                onValueChange = { onBpmChange(it.toInt()) },
                                valueRange = 40f..200f,
                                colors = SliderDefaults.colors(
                                    thumbColor = InkBlack,
                                    activeTrackColor = InkBlack,
                                    inactiveTrackColor = InkBlack.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            SmallInkBoxButton(
                                onClick = { onBpmChange(uiState.bpm - 5) },
                                tag = "main_bpm_minus"
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Slower", modifier = Modifier.size(16.dp))
                            }
                            SmallInkBoxButton(
                                onClick = { onBpmChange(uiState.bpm + 5) },
                                tag = "main_bpm_plus"
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Faster", modifier = Modifier.size(16.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = PaperSurface,
                                border = BorderStroke(1.4.dp, InkBlack),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(3.dp))
                                    .clickable(onClick = onTapTempo)
                                    .testTag("main_tap_tempo")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(AppStrings.tap(lang), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Mode & Root Selector Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InkPanel(
                        modifier = Modifier
                            .weight(1.45f)
                            .clickable { showModePickerSheet = true }
                            .testTag("mode_selector_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.modeLabel(lang),
                                    fontSize = 10.sp,
                                    color = InkMuted
                                )
                                Text(
                                    text = activeMode.name(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Pick mode",
                                tint = InkBlack
                            )
                        }
                    }

                    InkPanel(
                        modifier = Modifier
                            .weight(0.85f)
                            .clickable { showRootPickerSheet = true }
                            .testTag("root_selector_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.rootLabel(lang),
                                    fontSize = 10.sp,
                                    color = InkMuted
                                )
                                Text(
                                    text = uiState.selectedRoot.displayName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Pick root",
                                tint = InkBlack
                            )
                        }
                    }
                }
            }

            // 4. Quick Family Modes Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = AppStrings.familyModesPrefix(lang, activeMode.family.title(lang)),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(familyModes, key = { it.id }) { mode ->
                            val selected = mode.id == activeMode.id
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = if (selected) InkBlack else PaperSurface,
                                contentColor = if (selected) PaperSurface else InkBlack,
                                border = BorderStroke(1.4.dp, InkBlack),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(3.dp))
                                    .clickable { onSelectMode(mode.id) }
                                    .testTag("quick_mode_chip_${mode.id}")
                            ) {
                                Text(
                                    text = "${romanDegree(mode.degreeIndex)} ${mode.name(lang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. LIVE TABLATURE PANEL
            item {
                InkPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "${AppStrings.tablatureTitle(lang)}: ${uiState.selectedRoot.shortLabel} ${activeMode.name(lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack
                            )
                            Text(
                                text = uiState.selectedPosition.description(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TabPositionType.entries.forEach { pos ->
                                val selected = uiState.selectedPosition == pos
                                Surface(
                                    shape = RoundedCornerShape(3.dp),
                                    color = if (selected) InkBlack else PaperSurface,
                                    contentColor = if (selected) PaperSurface else InkBlack,
                                    border = BorderStroke(1.3.dp, InkBlack),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .clickable { onSelectPosition(pos) }
                                        .testTag("pos_chip_${pos.name}")
                                ) {
                                    Text(
                                        text = pos.title(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = if (uiState.showDegreesInTab) PaperSurfaceLow else InkBlack,
                                contentColor = if (uiState.showDegreesInTab) InkBlack else PaperSurface,
                                border = BorderStroke(1.3.dp, InkBlack),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .clickable(onClick = onToggleShowDegrees)
                                    .testTag("toggle_degrees_chip")
                            ) {
                                Text(
                                    text = if (uiState.showDegreesInTab) AppStrings.labelDegrees(lang) else AppStrings.labelNotes(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }
                        }

                        InkActionButton(
                            onClick = onTogglePlayback,
                            filled = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("play_tab_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlayingThis) AppStrings.stop(lang) else AppStrings.play(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        TablatureView(
                            notes = tabNotes,
                            activeStepIndex = activeStep,
                            showDegrees = uiState.showDegreesInTab,
                            language = lang,
                            onNoteClick = { note -> onPlaySingleNote(note.midiPitch) },
                            onCopiedTab = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(AppStrings.tabCopied(lang))
                                }
                            }
                        )
                    }
                }
            }

            // 6. CONSTRUCTION DESCRIPTION PANEL
            item {
                InkPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.constructionTitle(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack,
                                modifier = Modifier.weight(1f)
                            )
                            val isFav = activeMode.id in uiState.favoriteIds
                            val isMast = activeMode.id in uiState.masteredIds
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onToggleMastered(activeMode.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("main_mastered_button")
                                ) {
                                    Icon(
                                        imageVector = if (isMast) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = "Mastered",
                                        tint = InkBlack
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleFavorite(activeMode.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("main_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "Favorite",
                                        tint = InkBlack
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeMode.semitones.forEachIndexed { idx, semi ->
                                val note = NoteName.fromPitchClass(uiState.selectedRoot.pitchClass + semi)
                                val isRoot = semi == 0
                                val isChar = semi in activeMode.characteristicSemitones
                                Surface(
                                    onClick = { onPlaySingleNote(57 + semi + (uiState.selectedRoot.pitchClass - 9)) },
                                    shape = RoundedCornerShape(3.dp),
                                    color = if (isRoot) InkBlack else PaperSurface,
                                    contentColor = if (isRoot) PaperSurface else InkBlack,
                                    border = BorderStroke(1.3.dp, InkBlack),
                                    modifier = if (!isRoot && isChar) {
                                        Modifier.inkHatchFill(InkBlack.copy(alpha = 0.14f), 4.dp)
                                    } else {
                                        Modifier
                                    }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = activeMode.degreeLabels[idx],
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = note.shortLabel,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, InkBlack, RoundedCornerShape(3.dp))
                                .background(PaperSurfaceLow, RoundedCornerShape(3.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(AppStrings.intervalsLabel(lang), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Text(
                                    text = activeMode.formula(lang),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = InkBlack
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(AppStrings.chordsLabel(lang), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Text(
                                    text = activeMode.chordMatch,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = InkAccentRed
                                )
                            }
                        }

                        Text(
                            text = activeMode.summary(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBlack
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, InkBlack, RoundedCornerShape(3.dp))
                                .inkHatchFill(InkBlack.copy(alpha = 0.05f), 6.dp)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${AppStrings.tipPrefix(lang)}${activeMode.tip(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            // 7. INTERACTIVE FRETBOARD PANEL
            item {
                InkPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.fretboardTitle(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack
                            )
                            Text(
                                text = AppStrings.tapNoteHint(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        InteractiveFretboardView(
                            mode = activeMode,
                            root = uiState.selectedRoot,
                            highlightedPatternNotes = tabNotes,
                            activeStepIndex = activeStep,
                            showDegrees = uiState.showDegreesInTab,
                            onFretNoteClick = { note -> onPlaySingleNote(note.midiPitch) }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showModePickerSheet) {
        ModePickerBottomSheet(
            language = lang,
            selectedModeId = activeMode.id,
            onSelectMode = { modeId ->
                onSelectMode(modeId)
                showModePickerSheet = false
            },
            onDismiss = { showModePickerSheet = false }
        )
    }

    if (showRootPickerSheet) {
        RootPickerBottomSheet(
            language = lang,
            selectedRoot = uiState.selectedRoot,
            onSelectRoot = { note ->
                onSelectRoot(note)
                showRootPickerSheet = false
            },
            onDismiss = { showRootPickerSheet = false }
        )
    }
}

@Composable
private fun SmallInkBoxButton(
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(3.dp),
        color = PaperSurface,
        contentColor = InkBlack,
        border = BorderStroke(1.4.dp, InkBlack),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModePickerBottomSheet(
    language: AppLanguage,
    selectedModeId: String,
    onSelectMode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }
    var selectedFamily by remember { mutableStateOf<ModeFamily?>(null) }

    val filtered = remember(search, selectedFamily) {
        GuitarModeCatalog.allModes.filter { mode ->
            val famOk = selectedFamily == null || mode.family == selectedFamily
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() ||
                mode.nameUa.lowercase().contains(q) ||
                mode.nameEn.lowercase().contains(q) ||
                mode.altNameEn.lowercase().contains(q) ||
                mode.chordMatch.lowercase().contains(q)
            famOk && qOk
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.pickModeTitle(language),
                fontFamily = CaveatFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = InkBlack
            )

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(AppStrings.searchPlaceholder(language)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(3.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PaperSurface,
                    unfocusedContainerColor = PaperSurface,
                    focusedBorderColor = InkBlack,
                    unfocusedBorderColor = InkBlack
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    InkToggleButton(
                        selected = selectedFamily == null,
                        onClick = { selectedFamily = null }
                    ) {
                        Text(AppStrings.allCount(language, 30), fontSize = 12.sp)
                    }
                }
                items(ModeFamily.entries) { fam ->
                    InkToggleButton(
                        selected = selectedFamily == fam,
                        onClick = { selectedFamily = fam }
                    ) {
                        Text(fam.shortTitle(language), fontSize = 12.sp)
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { mode ->
                    val isSelected = mode.id == selectedModeId
                    Surface(
                        shape = RoundedCornerShape(3.dp),
                        color = if (isSelected) InkBlack else PaperSurface,
                        contentColor = if (isSelected) PaperSurface else InkBlack,
                        border = BorderStroke(1.4.dp, InkBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .clickable { onSelectMode(mode.id) }
                            .testTag("sheet_mode_${mode.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${romanDegree(mode.degreeIndex)}  ${mode.name(language)}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${mode.degreeLabels.joinToString(" ")}  •  ${mode.chordMatch}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (isSelected) PaperSurface.copy(alpha = 0.8f) else InkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RootPickerBottomSheet(
    language: AppLanguage,
    selectedRoot: NoteName,
    onSelectRoot: (NoteName) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PaperBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = AppStrings.pickRootTitle(language),
                fontFamily = CaveatFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = InkBlack
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                NoteName.entries.forEach { note ->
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
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = note.shortLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (language == AppLanguage.EN) note.englishName else note.ukrainianName,
                                fontSize = 11.sp,
                                color = if (isSelected) PaperSurface.copy(alpha = 0.8f) else InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
