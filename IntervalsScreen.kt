package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.AppLanguage
import com.example.model.GuitarInterval
import com.example.model.IntervalCategory
import com.example.model.NoteName
import com.example.theory.TablatureGenerator
import com.example.ui.AppStrings
import com.example.ui.GuitarModesUiState
import com.example.ui.components.InkPanel
import com.example.ui.components.InkToggleButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RootSelectorRow
import com.example.ui.components.TablatureView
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

@Composable
fun IntervalsScreen(
    uiState: GuitarModesUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectRoot: (NoteName) -> Unit,
    onSelectInterval: (GuitarInterval) -> Unit,
    onToggleListenInterval: () -> Unit,
    onPlaySingleNote: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val selectedInterval = uiState.selectedInterval
    val isPlaying = uiState.isPlayingInterval
    val tabNotes = remember(selectedInterval, uiState.selectedRoot) {
        TablatureGenerator.generateIntervalTab(selectedInterval, uiState.selectedRoot)
    }

    var activeCategory by remember { mutableStateOf(IntervalCategory.ALL) }
    val filteredIntervals = remember(activeCategory) {
        if (activeCategory == IntervalCategory.ALL) {
            GuitarInterval.entries.toList()
        } else {
            GuitarInterval.entries.filter { it.category == activeCategory }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground)
            .notebookPaperLines()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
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
                            text = AppStrings.intervalsTitle(lang),
                            fontFamily = CaveatFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 26.sp,
                            color = InkBlack,
                            maxLines = 2
                        )
                        Text(
                            text = AppStrings.intervalsSubtitle(lang),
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

            // Root Note Selector
            item {
                RootSelectorRow(
                    selectedRoot = uiState.selectedRoot,
                    onSelectRoot = onSelectRoot
                )
            }

            // Interval Tab Preview + Description + Listen Button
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedInterval.title(lang)} (${selectedInterval.shortBadge(lang)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = selectedInterval.character(lang),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkAccentRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = InkBlack,
                                contentColor = PaperSurface,
                                border = BorderStroke(1.4.dp, InkBlack),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(3.dp))
                                    .clickable(onClick = onToggleListenInterval)
                                    .testTag("intervals_top_listen_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = AppStrings.listenBar(lang),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = if (isPlaying) AppStrings.stop(lang) else AppStrings.listenBar(lang),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        TablatureView(
                            notes = tabNotes,
                            activeStepIndex = uiState.intervalActiveStepIndex,
                            showDegrees = uiState.showDegreesInTab,
                            language = lang,
                            dividerEvery = 0,
                            onNoteClick = { note -> onPlaySingleNote(note.midiPitch) },
                            onCopiedTab = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(AppStrings.tabCopied(lang))
                                }
                            }
                        )

                        Text(
                            text = AppStrings.intervalPositionsHint(lang, selectedInterval.semitones),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = InkMuted
                        )

                        Text(
                            text = selectedInterval.description(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkBlack
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(IntervalCategory.entries, key = { it.name }) { cat ->
                        InkToggleButton(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            modifier = Modifier.testTag("interval_cat_${cat.name}")
                        ) {
                            Text(
                                text = cat.title(lang),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Selectable Interval List
            items(filteredIntervals, key = { it.name }) { interval ->
                val isSelected = interval == selectedInterval
                InkPanel(
                    backgroundColor = if (isSelected) InkBlack else PaperSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable {
                            onSelectInterval(interval)
                            if (listState.firstVisibleItemIndex >= 2) {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(2)
                                }
                            }
                        }
                        .testTag("interval_card_${interval.name}")
                ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .size(width = 56.dp, height = 52.dp)
                                    .border(
                                        1.4.dp,
                                        if (isSelected) PaperSurface else InkBlack,
                                        RoundedCornerShape(3.dp)
                                    )
                                    .background(PaperSurfaceLow, RoundedCornerShape(3.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = interval.shortBadge(lang),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = if (isSelected) InkAccentRed else InkBlack
                                )
                                Text(
                                    text = interval.degreeCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = InkMuted
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = interval.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) PaperSurface else InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = interval.character(lang),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) PaperSurface.copy(alpha = 0.85f) else InkAccentRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
