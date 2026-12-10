package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuitarModeCatalog
import com.example.model.AppLanguage
import com.example.model.GuitarMode
import com.example.model.ModeFamily
import com.example.model.NoteName
import com.example.ui.AppStrings
import com.example.ui.GuitarModesUiState
import com.example.ui.LibraryFilter
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkPanel
import com.example.ui.components.InkToggleButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RootSelectorRow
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
fun LibraryScreen(
    uiState: GuitarModesUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (LibraryFilter) -> Unit,
    onRootSelect: (NoteName) -> Unit,
    onModeClick: (GuitarMode) -> Unit,
    onPlayPreview: (GuitarMode) -> Unit,
    onStopPlayback: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val totalCount = GuitarModeCatalog.allModes.size
    val masteredCount = uiState.masteredIds.size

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
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = AppStrings.navLibrary(lang),
                                fontFamily = CaveatFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = InkBlack
                            )
                            Text(
                                text = AppStrings.librarySubtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LanguageTogglePill(
                            language = lang,
                            onSelectLanguage = onSelectLanguage
                        )
                        Box(
                            modifier = Modifier
                                .border(1.4.dp, InkBlack, RoundedCornerShape(3.dp))
                                .background(PaperSurface, RoundedCornerShape(3.dp))
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = AppStrings.masteredBadge(lang, masteredCount, totalCount),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${AppStrings.keyLabel(lang)} ${uiState.selectedRoot.displayName(lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    RootSelectorRow(
                        selectedRoot = uiState.selectedRoot,
                        onSelectRoot = onRootSelect
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = AppStrings.searchPlaceholder(lang),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = InkBlack
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    tint = InkBlack
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(3.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PaperSurface,
                        unfocusedContainerColor = PaperSurface,
                        focusedBorderColor = InkBlack,
                        unfocusedBorderColor = InkBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("search_modes_input")
                )
            }

            item {
                val filterItems = listOf(
                    LibraryFilter.ALL to AppStrings.allCount(lang, totalCount),
                    LibraryFilter.FAVORITES to AppStrings.favoritesCount(lang, uiState.favoriteIds.size),
                    LibraryFilter.MELODIC_MINOR to "${ModeFamily.MELODIC_MINOR.shortTitle(lang)} (7)",
                    LibraryFilter.HARMONIC_MINOR to "${ModeFamily.HARMONIC_MINOR.shortTitle(lang)} (7)",
                    LibraryFilter.HARMONIC_MAJOR to "${ModeFamily.HARMONIC_MAJOR.shortTitle(lang)} (7)",
                    LibraryFilter.DOUBLE_HARMONIC to "${ModeFamily.DOUBLE_HARMONIC.shortTitle(lang)} (9)"
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filterItems, key = { it.first.name }) { (filter, label) ->
                        InkToggleButton(
                            selected = uiState.selectedFilter == filter,
                            onClick = { onFilterSelect(filter) },
                            modifier = Modifier.testTag("filter_chip_${filter.name}")
                        ) {
                            Text(text = label, fontSize = 12.sp)
                        }
                    }
                }
            }

            if (uiState.modes.isEmpty()) {
                item {
                    InkPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (uiState.selectedFilter == LibraryFilter.FAVORITES) {
                                    AppStrings.emptyFavorites(lang)
                                } else {
                                    AppStrings.emptySearch(lang)
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            InkActionButton(
                                onClick = {
                                    onSearchChange("")
                                    onFilterSelect(LibraryFilter.ALL)
                                },
                                filled = true
                            ) {
                                Text(AppStrings.showAll30(lang))
                            }
                        }
                    }
                }
            } else {
                items(uiState.modes, key = { it.id }) { mode ->
                    val isPlayingThis = uiState.isPlayingScale && uiState.activePlayingModeId == mode.id
                    val isSelectedOnTab = uiState.selectedModeId == mode.id
                    ModeLibraryCard(
                        mode = mode,
                        language = lang,
                        selectedRoot = uiState.selectedRoot,
                        isSelectedOnTab = isSelectedOnTab,
                        isFavorite = mode.id in uiState.favoriteIds,
                        isMastered = mode.id in uiState.masteredIds,
                        isPlayingPreview = isPlayingThis,
                        onClick = { onModeClick(mode) },
                        onPlayToggle = {
                            if (isPlayingThis) onStopPlayback() else onPlayPreview(mode)
                        },
                        onToggleFavorite = { onToggleFavorite(mode.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeLibraryCard(
    mode: GuitarMode,
    language: AppLanguage,
    selectedRoot: NoteName,
    isSelectedOnTab: Boolean,
    isFavorite: Boolean,
    isMastered: Boolean,
    isPlayingPreview: Boolean,
    onClick: () -> Unit,
    onPlayToggle: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    InkPanel(
        hatched = isSelectedOnTab,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .border(1.4.dp, InkBlack, RoundedCornerShape(3.dp))
                        .background(if (isSelectedOnTab) InkBlack else PaperSurfaceLow, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = romanDegree(mode.degreeIndex),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSelectedOnTab) PaperSurface else InkBlack
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${selectedRoot.shortLabel} ${mode.name(language)}",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isMastered) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Mastered",
                                tint = InkBlack,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = "${mode.family.shortTitle(language)} • ${mode.altNameEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onPlayToggle,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("play_preview_${mode.id}")
                ) {
                    Icon(
                        imageVector = if (isPlayingPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlayingPreview) "Stop" else "Listen",
                        tint = if (isPlayingPreview) InkAccentRed else InkBlack
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("favorite_toggle_${mode.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                        contentDescription = "Favorite",
                        tint = InkBlack
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .border(1.1.dp, InkBlack, RoundedCornerShape(3.dp))
                        .background(PaperSurfaceLow, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = mode.degreeLabels.joinToString(" "),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = InkBlack
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = mode.chordMatch,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkAccentRed,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = mode.summary(language),
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun romanDegree(degreeIndex: Int): String = when (degreeIndex) {
    1 -> "I"
    2 -> "II"
    3 -> "III"
    4 -> "IV"
    5 -> "V"
    6 -> "VI"
    7 -> "VII"
    else -> "★"
}
