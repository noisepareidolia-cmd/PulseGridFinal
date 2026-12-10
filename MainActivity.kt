package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Piano
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AppStrings
import com.example.ui.GuitarModesViewModel
import com.example.ui.screens.DictationScreen
import com.example.ui.screens.DurationsScreen
import com.example.ui.screens.IntervalsScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MainTabScreen
import com.example.ui.theme.GuitarModesTheme
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperSurface

private const val ROUTE_TAB = "tab"
private const val ROUTE_LIBRARY = "library"
private const val ROUTE_INTERVALS = "intervals"
private const val ROUTE_DURATIONS = "durations"
private const val ROUTE_DICTATION = "dictation"

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                PaperBackground.toArgb(),
                PaperBackground.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                PaperSurface.toArgb(),
                PaperSurface.toArgb()
            )
        )
        setContent {
            GuitarModesTheme {
                GuitarModesApp()
            }
        }
    }
}

@Composable
fun GuitarModesApp(
    viewModel: GuitarModesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val topDestinations = listOf(
        TopDestination(
            route = ROUTE_TAB,
            label = AppStrings.navTab(lang),
            selectedIcon = Icons.Rounded.Piano,
            unselectedIcon = Icons.Outlined.Piano,
            testTag = "nav_tab"
        ),
        TopDestination(
            route = ROUTE_LIBRARY,
            label = AppStrings.navLibrary(lang),
            selectedIcon = Icons.Rounded.LibraryMusic,
            unselectedIcon = Icons.Outlined.LibraryMusic,
            testTag = "nav_library"
        ),
        TopDestination(
            route = ROUTE_INTERVALS,
            label = AppStrings.navIntervals(lang),
            selectedIcon = Icons.Rounded.SwapVert,
            unselectedIcon = Icons.Outlined.SwapVert,
            testTag = "nav_intervals"
        ),
        TopDestination(
            route = ROUTE_DURATIONS,
            label = AppStrings.navDurations(lang),
            selectedIcon = Icons.Rounded.MusicNote,
            unselectedIcon = Icons.Outlined.MusicNote,
            testTag = "nav_durations"
        ),
        TopDestination(
            route = ROUTE_DICTATION,
            label = AppStrings.navDictation(lang),
            selectedIcon = Icons.Rounded.Draw,
            unselectedIcon = Icons.Outlined.Draw,
            testTag = "nav_dictation"
        )
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = PaperBackground,
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(InkBlack)
                        )
                        NavigationBar(
                            containerColor = PaperSurface,
                            tonalElevation = 0.dp
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PaperSurface,
                                        selectedTextColor = InkBlack,
                                        indicatorColor = InkBlack,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = PaperSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PaperSurface,
                                    selectedTextColor = InkBlack,
                                    indicatorColor = InkBlack,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_TAB,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_TAB) {
                        MainTabScreen(
                            uiState = uiState,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectMode = viewModel::selectMode,
                            onSelectRoot = viewModel::setRoot,
                            onSelectPosition = viewModel::setPosition,
                            onToggleShowDegrees = viewModel::toggleShowDegreesInTab,
                            onTogglePlayback = { viewModel.toggleScalePlayback() },
                            onBpmChange = viewModel::setBpm,
                            onTapTempo = viewModel::tapTempo,
                            onPlaySingleNote = viewModel::playSingleNote,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onToggleMastered = viewModel::toggleMastered
                        )
                    }

                    composable(ROUTE_LIBRARY) {
                        LibraryScreen(
                            uiState = uiState,
                            onSelectLanguage = viewModel::setLanguage,
                            onSearchChange = viewModel::setSearchQuery,
                            onFilterSelect = viewModel::setFilter,
                            onRootSelect = viewModel::setRoot,
                            onModeClick = { mode ->
                                viewModel.selectMode(mode.id)
                                navigateToTab(ROUTE_TAB)
                            },
                            onPlayPreview = viewModel::playModePreview,
                            onStopPlayback = viewModel::stopScalePlayback,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }

                    composable(ROUTE_INTERVALS) {
                        IntervalsScreen(
                            uiState = uiState,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectRoot = viewModel::setRoot,
                            onSelectInterval = viewModel::selectInterval,
                            onToggleListenInterval = viewModel::toggleIntervalPlayback,
                            onPlaySingleNote = viewModel::playSingleNote
                        )
                    }

                    composable(ROUTE_DURATIONS) {
                        DurationsScreen(
                            uiState = uiState,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectDuration = viewModel::selectDurationSymbol,
                            onToggleListenTopBar = viewModel::toggleSelectedDurationDemo
                        )
                    }

                    composable(ROUTE_DICTATION) {
                        DictationScreen(
                            uiState = uiState,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectTimeSignature = viewModel::selectDictationTimeSignature,
                            onSelectDifficulty = viewModel::selectDictationDifficulty,
                            onToggleMetronome = viewModel::toggleDictationMetronome,
                            onPlayExercise = viewModel::togglePlayDictationExercise,
                            onPlayUserPattern = viewModel::togglePlayUserRhythm,
                            onAddSymbol = viewModel::addDictationSymbol,
                            onRemoveSymbolAt = viewModel::removeDictationSymbolAt,
                            onUndoSymbol = viewModel::undoDictationSymbol,
                            onClearDrawing = viewModel::clearDictationDrawing,
                            onCheckDrawing = viewModel::checkDictationDrawing,
                            onRevealAnswer = viewModel::revealDictationAnswer,
                            onChangeExercise = viewModel::skipDictationExercise,
                            onNextExercise = viewModel::nextDictationExercise,
                            onResetStats = viewModel::resetDictationStats
                        )
                    }
                }
            }
        }
    }
}
