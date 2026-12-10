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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.RhythmCategory
import com.example.model.RhythmSymbol
import com.example.ui.AppStrings
import com.example.ui.GuitarModesUiState
import com.example.ui.components.InkPanel
import com.example.ui.components.InkToggleButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RhythmMeasureCanvas
import com.example.ui.components.RhythmSymbolIcon
import com.example.ui.components.notebookPaperLines
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkAccentRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PaperSurfaceLow

@Composable
fun DurationsScreen(
    uiState: GuitarModesUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDuration: (RhythmSymbol) -> Unit,
    onToggleListenTopBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val selectedSymbol = uiState.selectedDurationSymbol
    val isPlayingSelected = uiState.playingDurationDemo == selectedSymbol
    val previewPattern = remember(selectedSymbol) { selectedSymbol.demoBarPattern() }

    var activeCategory by remember { mutableStateOf(RhythmCategory.ALL) }
    val filteredSymbols = remember(activeCategory) {
        if (activeCategory == RhythmCategory.ALL) {
            RhythmSymbol.entries.toList()
        } else {
            RhythmSymbol.entries.filter { it.category == activeCategory }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground)
            .notebookPaperLines()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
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
                            text = AppStrings.durationsTitle(lang),
                            fontFamily = CaveatFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 26.sp,
                            color = InkBlack,
                            maxLines = 2
                        )
                        Text(
                            text = AppStrings.durationsSubtitle(lang),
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

            // Pinned TOP 4/4 Visual Measure Preview + ONLY Listen button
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
                                text = selectedSymbol.title(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedSymbol.beatLabel(lang)} • ${AppStrings.countPrefix(lang)} ${selectedSymbol.countLabel(lang)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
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
                                .clickable(onClick = onToggleListenTopBar)
                                .testTag("durations_top_listen_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlayingSelected) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = AppStrings.listenBar(lang),
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (isPlayingSelected) AppStrings.stop(lang) else AppStrings.listenBar(lang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    RhythmMeasureCanvas(
                        pattern = previewPattern,
                        activeSymbolIndex = uiState.durationDemoActiveIndex,
                        activeBeatPulse = uiState.durationBeatPulse
                    )

                    Text(
                        text = selectedSymbol.description(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkBlack
                    )
                }
            }

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(RhythmCategory.entries, key = { it.name }) { cat ->
                    InkToggleButton(
                        selected = activeCategory == cat,
                        onClick = { activeCategory = cat },
                        modifier = Modifier.testTag("duration_cat_${cat.name}")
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

            // Selectable Visual Forms List (No per-item Listen buttons!)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredSymbols, key = { it.name }) { symbol ->
                    val isSelected = symbol == selectedSymbol
                    InkPanel(
                        backgroundColor = if (isSelected) InkBlack else PaperSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDuration(symbol) }
                            .testTag("duration_card_${symbol.name}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .border(
                                        1.4.dp,
                                        if (isSelected) PaperSurface else InkBlack,
                                        RoundedCornerShape(3.dp)
                                    )
                                    .background(PaperSurfaceLow, RoundedCornerShape(3.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                RhythmSymbolIcon(
                                    symbol = symbol,
                                    inkColor = if (isSelected) InkAccentRed else InkBlack,
                                    modifier = Modifier.size(46.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = symbol.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) PaperSurface else InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${symbol.beatLabel(lang)} • ${symbol.countLabel(lang)}",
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
        }
    }
}
