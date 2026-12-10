package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GuitarAudioEngine
import com.example.data.GuitarModeCatalog
import com.example.data.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.DictationDifficulty
import com.example.model.DictationExercise
import com.example.model.GuitarInterval
import com.example.model.GuitarMode
import com.example.model.ModeFamily
import com.example.model.NoteName
import com.example.model.RhythmPatternCatalog
import com.example.model.RhythmSymbol
import com.example.model.RhythmTimeSignature
import com.example.model.TabNote
import com.example.model.TabPositionType
import com.example.theory.TablatureGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class LibraryFilter {
    ALL,
    FAVORITES,
    MELODIC_MINOR,
    HARMONIC_MINOR,
    HARMONIC_MAJOR,
    DOUBLE_HARMONIC
}

data class GuitarModesUiState(
    val language: AppLanguage = AppLanguage.UA,
    val modes: List<GuitarMode> = GuitarModeCatalog.allModes,
    val selectedModeId: String = "harmonic_minor",
    val searchQuery: String = "",
    val selectedFilter: LibraryFilter = LibraryFilter.ALL,
    val selectedRoot: NoteName = NoteName.A,
    val selectedPosition: TabPositionType = TabPositionType.THREE_NPS,
    val includeDescending: Boolean = true,
    val showDegreesInTab: Boolean = true,
    val favoriteIds: Set<String> = emptySet(),
    val masteredIds: Set<String> = emptySet(),
    val bpm: Int = 85,
    val isPlayingScale: Boolean = false,
    val activeStepIndex: Int? = null,
    val activePlayingModeId: String? = null,
    val loopScale: Boolean = true,
    // Durations & Rhythm Dictation
    val selectedDurationSymbol: RhythmSymbol = RhythmSymbol.DOTTED_QUARTER,
    val playingDurationDemo: RhythmSymbol? = null,
    val durationDemoActiveIndex: Int? = null,
    val durationBeatPulse: Int? = null,
    val dictationDifficulty: DictationDifficulty = DictationDifficulty.BASIC,
    val dictationTimeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
    val dictationMetronomeEnabled: Boolean = true,
    val dictationExercise: DictationExercise? = null,
    val isPlayingDictationExercise: Boolean = false,
    val isPlayingUserRhythm: Boolean = false,
    val dictationBeatPulse: Int? = null,
    val dictationUserActiveIndex: Int? = null,
    val dictationTargetActiveIndex: Int? = null,
    val dictationScore: Int = 0,
    val dictationStreak: Int = 0,
    val dictationHighScore: Int = 0,
    // Intervals on Tab
    val selectedInterval: GuitarInterval = GuitarInterval.MINOR_THIRD,
    val isPlayingInterval: Boolean = false,
    val intervalActiveStepIndex: Int? = null
) {
    val activeMode: GuitarMode
        get() = GuitarModeCatalog.findById(selectedModeId)
}

class GuitarModesViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    val audioEngine = GuitarAudioEngine()

    private val _selectedModeId = MutableStateFlow("harmonic_minor")
    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(LibraryFilter.ALL)
    private val _selectedPosition = MutableStateFlow(TabPositionType.THREE_NPS)
    private val _includeDescending = MutableStateFlow(true)
    private val _showDegreesInTab = MutableStateFlow(true)

    private val _isPlayingScale = MutableStateFlow(false)
    private val _activeStepIndex = MutableStateFlow<Int?>(null)
    private val _activePlayingModeId = MutableStateFlow<String?>(null)
    private val _loopScale = MutableStateFlow(true)

    private val _selectedDurationSymbol = MutableStateFlow(RhythmSymbol.DOTTED_QUARTER)
    private val _playingDurationDemo = MutableStateFlow<RhythmSymbol?>(null)
    private val _durationDemoActiveIndex = MutableStateFlow<Int?>(null)
    private val _durationBeatPulse = MutableStateFlow<Int?>(null)
    private val _dictationDifficulty = MutableStateFlow(DictationDifficulty.BASIC)
    private val _dictationTimeSignature = MutableStateFlow(RhythmTimeSignature.FOUR_FOUR)
    private val _dictationMetronomeEnabled = MutableStateFlow(true)
    private val _dictationExercise = MutableStateFlow<DictationExercise?>(null)
    private val _isPlayingDictationExercise = MutableStateFlow(false)
    private val _isPlayingUserRhythm = MutableStateFlow(false)
    private val _dictationBeatPulse = MutableStateFlow<Int?>(null)
    private val _dictationUserActiveIndex = MutableStateFlow<Int?>(null)
    private val _dictationTargetActiveIndex = MutableStateFlow<Int?>(null)
    private val _dictationScore = MutableStateFlow(0)
    private val _dictationStreak = MutableStateFlow(0)

    private val _selectedInterval = MutableStateFlow(GuitarInterval.MINOR_THIRD)
    private val _isPlayingInterval = MutableStateFlow(false)
    private val _intervalActiveStepIndex = MutableStateFlow<Int?>(null)

    private var scaleJob: Job? = null
    private var rhythmJob: Job? = null
    private val tapTimestamps = ArrayDeque<Long>()
    private val _seenDictationPatterns =
        mutableMapOf<Pair<RhythmTimeSignature, DictationDifficulty>, MutableSet<List<RhythmSymbol>>>()

    private data class IntervalDemoSlice(
        val selected: GuitarInterval,
        val isPlaying: Boolean,
        val activeStepIndex: Int?
    )

    private data class DurationDemoSlice(
        val selected: RhythmSymbol,
        val playing: RhythmSymbol?,
        val activeIndex: Int?,
        val beatPulse: Int?,
        val intervalDemo: IntervalDemoSlice
    )

    private data class PlaybackFlags(
        val isPlaying: Boolean,
        val activeStep: Int?,
        val activeModeId: String?,
        val loop: Boolean,
        val durationDemo: DurationDemoSlice
    )

    private data class FilterSlice(
        val query: String,
        val filter: LibraryFilter,
        val root: NoteName,
        val position: TabPositionType,
        val includeDescending: Boolean
    )

    private data class PrefsSlice(
        val showDegrees: Boolean,
        val favoriteIds: Set<String>,
        val masteredIds: Set<String>,
        val bpm: Int,
        val language: AppLanguage
    )

    private data class DictationPlaybackSlice(
        val difficulty: DictationDifficulty,
        val timeSignature: RhythmTimeSignature,
        val metronomeEnabled: Boolean,
        val exercise: DictationExercise?,
        val playingExercise: Boolean,
        val playingUser: Boolean
    )

    private data class DictationMetaSlice(
        val beatPulse: Int?,
        val userIdx: Int?,
        val targetIdx: Int?,
        val score: Int,
        val streak: Int
    )

    private data class DictationCombinedSlice(
        val modeId: String,
        val playback: DictationPlaybackSlice,
        val meta: DictationMetaSlice,
        val highScore: Int
    )

    private val intervalDemoFlow = combine(
        _selectedInterval,
        _isPlayingInterval,
        _intervalActiveStepIndex
    ) { sel, playing, step ->
        IntervalDemoSlice(sel, playing, step)
    }

    private val durationDemoFlow = combine(
        _selectedDurationSymbol,
        _playingDurationDemo,
        _durationDemoActiveIndex,
        _durationBeatPulse,
        intervalDemoFlow
    ) { sel, playing, activeIdx, pulse, intervalDemo ->
        DurationDemoSlice(sel, playing, activeIdx, pulse, intervalDemo)
    }

    private val playbackFlow = combine(
        _isPlayingScale,
        _activeStepIndex,
        _activePlayingModeId,
        _loopScale,
        durationDemoFlow
    ) { isPlaying, step, modeId, loop, demo ->
        PlaybackFlags(isPlaying, step, modeId, loop, demo)
    }

    private val dictationFlow = combine(
        _selectedModeId,
        combine(
            combine(_dictationDifficulty, _dictationTimeSignature) { d, t -> d to t },
            _dictationMetronomeEnabled,
            _dictationExercise,
            _isPlayingDictationExercise,
            _isPlayingUserRhythm
        ) { (diff, ts), met, ex, playingEx, playingUsr ->
            DictationPlaybackSlice(diff, ts, met, ex, playingEx, playingUsr)
        },
        combine(
            _dictationBeatPulse,
            _dictationUserActiveIndex,
            _dictationTargetActiveIndex,
            _dictationScore,
            _dictationStreak
        ) { pulse, uIdx, tIdx, score, streak ->
            DictationMetaSlice(pulse, uIdx, tIdx, score, streak)
        },
        prefsRepo.quizHighScore
    ) { modeId, playSlice, metaSlice, highScore ->
        DictationCombinedSlice(modeId, playSlice, metaSlice, highScore)
    }

    val uiState: StateFlow<GuitarModesUiState> = combine(
        combine(
            _searchQuery,
            _selectedFilter,
            prefsRepo.selectedRoot,
            _selectedPosition,
            _includeDescending
        ) { q, f, root, pos, desc ->
            FilterSlice(q, f, root, pos, desc)
        },
        combine(
            _showDegreesInTab,
            prefsRepo.favoriteModes,
            prefsRepo.masteredModes,
            prefsRepo.selectedBpm,
            prefsRepo.appLanguage
        ) { showDeg, favs, mastered, bpm, lang ->
            PrefsSlice(showDeg, favs, mastered, bpm, lang)
        },
        playbackFlow,
        dictationFlow
    ) { filterSlice, prefsSlice, playback, dict ->
        val query = filterSlice.query
        val filter = filterSlice.filter

        val filteredModes = GuitarModeCatalog.allModes.filter { mode ->
            val matchesFilter = when (filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.FAVORITES -> mode.id in prefsSlice.favoriteIds
                LibraryFilter.MELODIC_MINOR -> mode.family == ModeFamily.MELODIC_MINOR
                LibraryFilter.HARMONIC_MINOR -> mode.family == ModeFamily.HARMONIC_MINOR
                LibraryFilter.HARMONIC_MAJOR -> mode.family == ModeFamily.HARMONIC_MAJOR
                LibraryFilter.DOUBLE_HARMONIC -> mode.family == ModeFamily.DOUBLE_HARMONIC
            }
            val matchesQuery = if (query.isBlank()) true else {
                val qLower = query.trim().lowercase()
                mode.nameUa.lowercase().contains(qLower) ||
                    mode.nameEn.lowercase().contains(qLower) ||
                    mode.altNameEn.lowercase().contains(qLower) ||
                    mode.chordMatch.lowercase().contains(qLower) ||
                    mode.degreeLabels.joinToString(" ").lowercase().contains(qLower) ||
                    mode.moodTags.any { it.lowercase().contains(qLower) } ||
                    mode.constructionSummary.lowercase().contains(qLower) ||
                    mode.constructionSummaryEn.lowercase().contains(qLower)
            }
            matchesFilter && matchesQuery
        }

        GuitarModesUiState(
            language = prefsSlice.language,
            modes = filteredModes,
            selectedModeId = dict.modeId,
            searchQuery = query,
            selectedFilter = filter,
            selectedRoot = filterSlice.root,
            selectedPosition = filterSlice.position,
            includeDescending = filterSlice.includeDescending,
            showDegreesInTab = prefsSlice.showDegrees,
            favoriteIds = prefsSlice.favoriteIds,
            masteredIds = prefsSlice.masteredIds,
            bpm = prefsSlice.bpm,
            isPlayingScale = playback.isPlaying,
            activeStepIndex = playback.activeStep,
            activePlayingModeId = playback.activeModeId,
            loopScale = playback.loop,
            selectedDurationSymbol = playback.durationDemo.selected,
            playingDurationDemo = playback.durationDemo.playing,
            durationDemoActiveIndex = playback.durationDemo.activeIndex,
            durationBeatPulse = playback.durationDemo.beatPulse,
            dictationDifficulty = dict.playback.difficulty,
            dictationTimeSignature = dict.playback.timeSignature,
            dictationMetronomeEnabled = dict.playback.metronomeEnabled,
            dictationExercise = dict.playback.exercise,
            isPlayingDictationExercise = dict.playback.playingExercise,
            isPlayingUserRhythm = dict.playback.playingUser,
            dictationBeatPulse = dict.meta.beatPulse,
            dictationUserActiveIndex = dict.meta.userIdx,
            dictationTargetActiveIndex = dict.meta.targetIdx,
            dictationScore = dict.meta.score,
            dictationStreak = dict.meta.streak,
            dictationHighScore = dict.highScore,
            selectedInterval = playback.durationDemo.intervalDemo.selected,
            isPlayingInterval = playback.durationDemo.intervalDemo.isPlaying,
            intervalActiveStepIndex = playback.durationDemo.intervalDemo.activeStepIndex
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GuitarModesUiState()
    )

    init {
        _dictationExercise.value = generateNonRepeatingExercise(
            difficulty = DictationDifficulty.BASIC,
            timeSignature = RhythmTimeSignature.FOUR_FOUR
        )
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun selectMode(modeId: String) {
        stopScalePlayback()
        _selectedModeId.value = modeId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: LibraryFilter) {
        _selectedFilter.value = filter
    }

    fun setRoot(root: NoteName) {
        stopScalePlayback()
        viewModelScope.launch {
            prefsRepo.setSelectedRoot(root)
        }
    }

    fun setPosition(position: TabPositionType) {
        stopScalePlayback()
        _selectedPosition.value = position
    }

    fun toggleShowDegreesInTab() {
        _showDegreesInTab.value = !_showDegreesInTab.value
    }

    fun setBpm(newBpm: Int) {
        val clamped = newBpm.coerceIn(40, 200)
        viewModelScope.launch {
            prefsRepo.setSelectedBpm(clamped)
        }
    }

    fun toggleFavorite(modeId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavorite(modeId)
        }
    }

    fun toggleMastered(modeId: String) {
        viewModelScope.launch {
            prefsRepo.toggleMastered(modeId)
        }
    }

    fun playSingleNote(midiPitch: Int) {
        audioEngine.playMidiNote(midiPitch, durationMs = 560)
    }

    fun playModePreview(mode: GuitarMode) {
        val root = uiState.value.selectedRoot
        val notes = TablatureGenerator.generateTab(
            mode = mode,
            root = root,
            position = TabPositionType.BOX_6TH,
            includeDescending = false
        ).take(8)
        startNoteSequencePlayback(mode.id, notes, bpmOverride = 126, loopOverride = false)
    }

    fun toggleScalePlayback(mode: GuitarMode = uiState.value.activeMode) {
        if (_isPlayingScale.value && _activePlayingModeId.value == mode.id) {
            stopScalePlayback()
            return
        }
        val state = uiState.value
        val notes = TablatureGenerator.generateTab(
            mode = mode,
            root = state.selectedRoot,
            position = state.selectedPosition,
            includeDescending = state.includeDescending
        )
        startNoteSequencePlayback(
            modeId = mode.id,
            notes = notes,
            bpmOverride = null,
            loopOverride = null
        )
    }

    private fun startNoteSequencePlayback(
        modeId: String,
        notes: List<TabNote>,
        bpmOverride: Int?,
        loopOverride: Boolean?
    ) {
        stopScalePlayback()
        stopRhythmPlayback()
        if (notes.isEmpty()) return

        _isPlayingScale.value = true
        _activePlayingModeId.value = modeId

        scaleJob = viewModelScope.launch {
            var idx = 0
            while (isActive) {
                val note = notes[idx]
                _activeStepIndex.value = note.stepIndex
                val effectiveBpm = (bpmOverride ?: uiState.value.bpm).coerceAtLeast(40)
                val stepDelayMs = 60_000L / effectiveBpm

                audioEngine.playMidiNote(
                    note.midiPitch,
                    durationMs = (stepDelayMs * 0.92).toInt().coerceIn(220, 900)
                )
                delay(stepDelayMs)

                idx++
                if (idx >= notes.size) {
                    val shouldLoop = loopOverride ?: _loopScale.value
                    if (shouldLoop) {
                        idx = 0
                    } else {
                        break
                    }
                }
            }
            _isPlayingScale.value = false
            _activeStepIndex.value = null
            _activePlayingModeId.value = null
        }
    }

    fun stopScalePlayback() {
        scaleJob?.cancel()
        scaleJob = null
        _isPlayingScale.value = false
        _activeStepIndex.value = null
        _activePlayingModeId.value = null
    }

    fun tapTempo() {
        val now = System.currentTimeMillis()
        if (tapTimestamps.isNotEmpty() && now - tapTimestamps.last() > 2200L) {
            tapTimestamps.clear()
        }
        tapTimestamps.addLast(now)
        while (tapTimestamps.size > 5) {
            tapTimestamps.removeFirst()
        }
        if (tapTimestamps.size >= 2) {
            val intervals = tapTimestamps.zipWithNext { a, b -> b - a }
            val avgMs = intervals.average()
            if (avgMs > 0) {
                val calculatedBpm = (60_000.0 / avgMs).toInt().coerceIn(40, 200)
                setBpm(calculatedBpm)
            }
        }
    }

    // --- Durations Reference Demo ---

    fun selectDurationSymbol(symbol: RhythmSymbol) {
        if (_selectedDurationSymbol.value != symbol) {
            stopRhythmPlayback()
            _selectedDurationSymbol.value = symbol
        }
    }

    fun toggleSelectedDurationDemo() {
        val symbol = _selectedDurationSymbol.value
        if (_playingDurationDemo.value == symbol) {
            stopRhythmPlayback()
            return
        }
        stopScalePlayback()
        stopRhythmPlayback()

        val demoPattern = symbol.demoBarPattern()
        _playingDurationDemo.value = symbol
        rhythmJob = viewModelScope.launch {
            playRhythmSequence(
                pattern = demoPattern,
                bpm = 74,
                onSymbolIndex = { idx -> _durationDemoActiveIndex.value = idx },
                onBeatPulse = { beat -> _durationBeatPulse.value = beat }
            )
            _playingDurationDemo.value = null
            _durationDemoActiveIndex.value = null
            _durationBeatPulse.value = null
        }
    }

    // --- Practical Rhythm Dictation ---

    private fun generateNonRepeatingExercise(
        difficulty: DictationDifficulty,
        timeSignature: RhythmTimeSignature
    ): DictationExercise {
        val key = timeSignature to difficulty
        val seen = _seenDictationPatterns.getOrPut(key) { mutableSetOf() }
        val currentNormalized = _dictationExercise.value
            ?.takeIf { it.difficulty == difficulty && it.timeSignature == timeSignature }
            ?.pattern
            ?.let { RhythmPatternCatalog.normalizeEquivalent(it) }

        val exclude: Set<List<RhythmSymbol>> = if (currentNormalized != null) {
            seen + setOf(currentNormalized)
        } else {
            seen.toSet()
        }

        val unseenPattern = RhythmPatternCatalog.tryGenerateUnseenPattern(
            difficulty = difficulty,
            timeSignature = timeSignature,
            excludeNormalized = exclude
        )

        val chosen = if (unseenPattern != null) {
            unseenPattern
        } else {
            seen.clear()
            if (currentNormalized != null) {
                seen.add(currentNormalized)
            }
            RhythmPatternCatalog.generateRandomPattern(
                difficulty = difficulty,
                timeSignature = timeSignature,
                excludeNormalized = seen
            )
        }

        seen.add(RhythmPatternCatalog.normalizeEquivalent(chosen))
        return DictationExercise(
            id = "dict_${timeSignature.name}_${difficulty.name}_${System.nanoTime()}",
            difficulty = difficulty,
            timeSignature = timeSignature,
            pattern = chosen
        )
    }

    fun selectDictationDifficulty(difficulty: DictationDifficulty) {
        stopRhythmPlayback()
        _dictationDifficulty.value = difficulty
        _dictationExercise.value = generateNonRepeatingExercise(
            difficulty = difficulty,
            timeSignature = _dictationTimeSignature.value
        )
    }

    fun selectDictationTimeSignature(timeSignature: RhythmTimeSignature) {
        stopRhythmPlayback()
        _dictationTimeSignature.value = timeSignature
        _dictationExercise.value = generateNonRepeatingExercise(
            difficulty = _dictationDifficulty.value,
            timeSignature = timeSignature
        )
    }

    fun toggleDictationMetronome() {
        _dictationMetronomeEnabled.value = !_dictationMetronomeEnabled.value
    }

    fun addDictationSymbol(symbol: RhythmSymbol) {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed) return
        if (current.usedBeats + symbol.beats > current.targetBeats + 0.01) return
        _dictationExercise.value = current.copy(userPattern = current.userPattern + symbol)
    }

    fun removeDictationSymbolAt(index: Int) {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed || index !in current.userPattern.indices) return
        val updated = current.userPattern.toMutableList().apply { removeAt(index) }
        _dictationExercise.value = current.copy(userPattern = updated)
    }

    fun undoDictationSymbol() {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed || current.userPattern.isEmpty()) return
        _dictationExercise.value = current.copy(userPattern = current.userPattern.dropLast(1))
    }

    fun clearDictationDrawing() {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed) return
        _dictationExercise.value = current.copy(userPattern = emptyList())
    }

    fun checkDictationDrawing() {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed || !current.isMeasureComplete) return
        stopRhythmPlayback()

        val correct = RhythmPatternCatalog.areEquivalent(current.userPattern, current.pattern)
        _dictationExercise.value = current.copy(isChecked = true, isCorrect = correct)

        if (correct) {
            val newStreak = _dictationStreak.value + 1
            val points = current.difficulty.basePoints + (newStreak - 1) * 5
            val newScore = _dictationScore.value + points
            _dictationStreak.value = newStreak
            _dictationScore.value = newScore
            viewModelScope.launch {
                prefsRepo.recordQuizScore(newScore)
            }
        } else {
            _dictationStreak.value = 0
        }
    }

    fun revealDictationAnswer() {
        val current = _dictationExercise.value ?: return
        if (current.isChecked || current.isRevealed) return
        _dictationExercise.value = current.copy(isRevealed = true)
    }

    fun skipDictationExercise() {
        nextDictationExercise()
    }

    fun nextDictationExercise() {
        stopRhythmPlayback()
        _dictationExercise.value = generateNonRepeatingExercise(
            difficulty = _dictationDifficulty.value,
            timeSignature = _dictationTimeSignature.value
        )
    }

    fun resetDictationStats() {
        stopRhythmPlayback()
        _dictationScore.value = 0
        _dictationStreak.value = 0
        _dictationExercise.value = generateNonRepeatingExercise(
            difficulty = _dictationDifficulty.value,
            timeSignature = _dictationTimeSignature.value
        )
    }

    fun togglePlayDictationExercise() {
        if (_isPlayingDictationExercise.value) {
            stopRhythmPlayback()
            return
        }
        val exercise = _dictationExercise.value ?: return
        stopScalePlayback()
        stopRhythmPlayback()

        _isPlayingDictationExercise.value = true
        val showTargetIndices = exercise.isChecked || exercise.isRevealed

        rhythmJob = viewModelScope.launch {
            playRhythmSequence(
                pattern = exercise.pattern,
                timeSignature = exercise.timeSignature,
                bpm = exercise.difficulty.bpm,
                withMetronome = _dictationMetronomeEnabled.value,
                onSymbolIndex = { idx ->
                    if (showTargetIndices) {
                        _dictationTargetActiveIndex.value = idx
                    }
                },
                onBeatPulse = { beat -> _dictationBeatPulse.value = beat }
            )
            _isPlayingDictationExercise.value = false
            _dictationBeatPulse.value = null
            _dictationTargetActiveIndex.value = null
        }
    }

    fun togglePlayUserRhythm() {
        if (_isPlayingUserRhythm.value) {
            stopRhythmPlayback()
            return
        }
        val exercise = _dictationExercise.value ?: return
        if (exercise.userPattern.isEmpty()) return
        stopScalePlayback()
        stopRhythmPlayback()

        _isPlayingUserRhythm.value = true
        rhythmJob = viewModelScope.launch {
            playRhythmSequence(
                pattern = exercise.userPattern,
                timeSignature = exercise.timeSignature,
                bpm = exercise.difficulty.bpm,
                withMetronome = _dictationMetronomeEnabled.value,
                onSymbolIndex = { idx -> _dictationUserActiveIndex.value = idx },
                onBeatPulse = { beat -> _dictationBeatPulse.value = beat }
            )
            _isPlayingUserRhythm.value = false
            _dictationBeatPulse.value = null
            _dictationUserActiveIndex.value = null
        }
    }

    private suspend fun playRhythmSequence(
        pattern: List<RhythmSymbol>,
        timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
        bpm: Int,
        withMetronome: Boolean = false,
        onSymbolIndex: (Int?) -> Unit,
        onBeatPulse: (Int?) -> Unit
    ) {
        val beatMs = 60_000L / bpm.coerceIn(50, 140)
        val beatNs = beatMs * 1_000_000.0
        val rootMidi = 57 + (uiState.value.selectedRoot.pitchClass - 9) // A3-centered guitar register
        val scaleSemis = uiState.value.activeMode.semitones

        val pulseStep = timeSignature.gridStepBeats
        val pulseCount = timeSignature.gridDivisions
        val totalPatternBeats = pattern.sumOf { it.beats }.coerceAtLeast(0.5)
        val totalMetronomeTicks = kotlin.math.ceil(totalPatternBeats / pulseStep - 0.001).toInt().coerceAtLeast(1)
        val startNs = System.nanoTime()

        coroutineScope {
            if (withMetronome) {
                launch {
                    for (tick in 0 until totalMetronomeTicks) {
                        val targetNs = startNs + (tick * pulseStep * beatNs).toLong()
                        val waitMs = ((targetNs - System.nanoTime()) / 1_000_000L).coerceAtLeast(0L)
                        if (waitMs > 0L) delay(waitMs)
                        val gridBeat = (tick % pulseCount) + 1
                        onBeatPulse(gridBeat)
                        audioEngine.playMetronomeClick(accent = tick % pulseCount == 0)
                    }
                }
            }

            launch {
                var cursorBeats = 0.0
                var noteStep = 0
                pattern.forEachIndexed { index, symbol ->
                    val symTargetNs = startNs + (cursorBeats * beatNs).toLong()
                    val symWaitMs = ((symTargetNs - System.nanoTime()) / 1_000_000L).coerceAtLeast(0L)
                    if (symWaitMs > 0L) delay(symWaitMs)

                    onSymbolIndex(index)
                    if (!withMetronome) {
                        val currentBeat = (kotlin.math.floor((cursorBeats + 0.001) / pulseStep).toInt() % pulseCount) + 1
                        onBeatPulse(currentBeat)
                    }

                    if (!symbol.isRest) {
                        if (
                            symbol == RhythmSymbol.TRIPLET_GROUP ||
                            symbol == RhythmSymbol.QUARTER_TRIPLET ||
                            symbol == RhythmSymbol.QUINTUPLET_GROUP ||
                            symbol == RhythmSymbol.SEXTOLET_GROUP ||
                            symbol == RhythmSymbol.SEPTUPLET_GROUP
                        ) {
                            val count = when (symbol) {
                                RhythmSymbol.TRIPLET_GROUP, RhythmSymbol.QUARTER_TRIPLET -> 3
                                RhythmSymbol.QUINTUPLET_GROUP -> 5
                                RhythmSymbol.SEXTOLET_GROUP -> 6
                                RhythmSymbol.SEPTUPLET_GROUP -> 7
                                else -> 3
                            }
                            val subBeatSpan = symbol.beats / count
                            val stepMs = (subBeatSpan * beatMs).toLong()
                            repeat(count) { k ->
                                val subTargetNs = startNs + ((cursorBeats + k * subBeatSpan) * beatNs).toLong()
                                val subWaitMs = ((subTargetNs - System.nanoTime()) / 1_000_000L).coerceAtLeast(0L)
                                if (subWaitMs > 0L) delay(subWaitMs)
                                val semi = scaleSemis[noteStep % scaleSemis.size]
                                audioEngine.playMidiNote(rootMidi + semi, durationMs = (stepMs * 0.90).toInt().coerceIn(90, 600))
                                noteStep++
                            }
                        } else if (symbol == RhythmSymbol.SYNCOPATION_EIGHTH) {
                            val offsets = listOf(0.0 to 0.5, 0.5 to 1.0, 1.5 to 0.5)
                            offsets.forEach { (relBeat, beatSpan) ->
                                val subTargetNs = startNs + ((cursorBeats + relBeat) * beatNs).toLong()
                                val subWaitMs = ((subTargetNs - System.nanoTime()) / 1_000_000L).coerceAtLeast(0L)
                                if (subWaitMs > 0L) delay(subWaitMs)
                                val semi = scaleSemis[noteStep % scaleSemis.size]
                                val durMs = (beatSpan * beatMs * 0.92).toInt().coerceIn(140, 1200)
                                audioEngine.playMidiNote(rootMidi + semi, durationMs = durMs)
                                noteStep++
                            }
                        } else {
                            val semi = scaleSemis[noteStep % scaleSemis.size]
                            val totalDelay = (symbol.beats * beatMs).toLong()
                            val durMs = (totalDelay * 0.92).toInt().coerceIn(90, 3200)
                            audioEngine.playMidiNote(rootMidi + semi, durationMs = durMs)
                            noteStep++
                        }
                    }
                    cursorBeats += symbol.beats
                }

                val endNs = startNs + (cursorBeats * beatNs).toLong()
                val endWaitMs = ((endNs - System.nanoTime()) / 1_000_000L).coerceAtLeast(0L)
                if (endWaitMs > 0L) delay(endWaitMs)
            }
        }

        onSymbolIndex(null)
        onBeatPulse(null)
    }

    // --- Intervals on Tab ---

    fun selectInterval(interval: GuitarInterval) {
        if (_selectedInterval.value != interval) {
            stopRhythmPlayback()
            _selectedInterval.value = interval
        }
    }

    fun toggleIntervalPlayback() {
        if (_isPlayingInterval.value) {
            stopRhythmPlayback()
            return
        }
        stopScalePlayback()
        stopRhythmPlayback()

        val interval = _selectedInterval.value
        val root = uiState.value.selectedRoot
        val notes = TablatureGenerator.generateIntervalTab(interval, root)
        if (notes.isEmpty()) return

        _isPlayingInterval.value = true
        rhythmJob = viewModelScope.launch {
            _intervalActiveStepIndex.value = 0
            audioEngine.playMidiNote(notes[0].midiPitch, durationMs = 540)
            delay(480)

            if (notes.size >= 2) {
                _intervalActiveStepIndex.value = 1
                audioEngine.playMidiNote(notes[1].midiPitch, durationMs = 700)
                delay(650)

                // Play both notes together harmonically
                _intervalActiveStepIndex.value = null
                audioEngine.playMidiNote(notes[0].midiPitch, durationMs = 820)
                audioEngine.playMidiNote(notes[1].midiPitch, durationMs = 820)
                delay(800)
            }

            _isPlayingInterval.value = false
            _intervalActiveStepIndex.value = null
        }
    }

    fun stopRhythmPlayback() {
        rhythmJob?.cancel()
        rhythmJob = null
        _playingDurationDemo.value = null
        _durationDemoActiveIndex.value = null
        _durationBeatPulse.value = null
        _isPlayingDictationExercise.value = false
        _isPlayingUserRhythm.value = false
        _dictationBeatPulse.value = null
        _dictationUserActiveIndex.value = null
        _dictationTargetActiveIndex.value = null
        _isPlayingInterval.value = false
        _intervalActiveStepIndex.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopScalePlayback()
        stopRhythmPlayback()
        audioEngine.release()
    }
}
