package com.example.theory

import com.example.model.GuitarInterval
import com.example.model.GuitarMode
import com.example.model.NoteName
import com.example.model.TabNote
import com.example.model.TabPositionType

object TablatureGenerator {

    // Standard tuning open MIDI pitches: index 0 = 1st string (e4 = 64), index 5 = 6th string (E2 = 40)
    val OPEN_STRING_MIDI = intArrayOf(64, 59, 55, 50, 45, 40)
    val STRING_LABELS = listOf("e", "B", "G", "D", "A", "E")

    fun generateTab(
        mode: GuitarMode,
        root: NoteName,
        position: TabPositionType,
        includeDescending: Boolean = false
    ): List<TabNote> {
        val ascending = when (position) {
            TabPositionType.THREE_NPS -> generateThreeNotesPerString(mode, root)
            TabPositionType.BOX_6TH -> generateCompactBox(mode, root, startString = 5)
            TabPositionType.BOX_5TH -> generateCompactBox(mode, root, startString = 4)
        }
        if (!includeDescending || ascending.size <= 1) return ascending

        val descending = ascending.dropLast(1).reversed().mapIndexed { offset, note ->
            note.copy(stepIndex = ascending.size + offset)
        }
        return ascending + descending
    }

    private fun generateThreeNotesPerString(
        mode: GuitarMode,
        root: NoteName
    ): List<TabNote> {
        val startString = 5
        val openPitch = OPEN_STRING_MIDI[startString]
        val baseFret = ((root.pitchClass - (openPitch % 12)) + 12) % 12
        val startMidi = openPitch + baseFret

        // Build 18 ascending scale pitches (3 notes x 6 strings)
        val scalePitches = collectScalePitches(
            mode = mode,
            root = root,
            startMidi = startMidi,
            count = 18
        )

        val notes = mutableListOf<TabNote>()
        for (idx in scalePitches.indices) {
            val stringIdx = 5 - (idx / 3) // 5,5,5, 4,4,4, 3,3,3, 2,2,2, 1,1,1, 0,0,0
            val midi = scalePitches[idx]
            val fret = midi - OPEN_STRING_MIDI[stringIdx]
            // Guard against negative frets on rare edge cases by shifting octave up
            if (fret < 0) {
                return generateThreeNotesPerStringOctaveUp(mode, root, startMidi + 12)
            }
            notes.add(buildTabNote(idx, stringIdx, fret, midi, mode, root))
        }
        return notes
    }

    private fun generateThreeNotesPerStringOctaveUp(
        mode: GuitarMode,
        root: NoteName,
        startMidi: Int
    ): List<TabNote> {
        val scalePitches = collectScalePitches(mode, root, startMidi, 18)
        return scalePitches.mapIndexed { idx, midi ->
            val stringIdx = 5 - (idx / 3)
            val fret = midi - OPEN_STRING_MIDI[stringIdx]
            buildTabNote(idx, stringIdx, fret, midi, mode, root)
        }
    }

    private fun generateCompactBox(
        mode: GuitarMode,
        root: NoteName,
        startString: Int
    ): List<TabNote> {
        val openPitch = OPEN_STRING_MIDI[startString]
        val rootFret = ((root.pitchClass - (openPitch % 12)) + 12) % 12
        val startMidi = openPitch + rootFret

        // Define comfortable 5-fret box window around rootFret
        val minFret = (rootFret - 1).coerceAtLeast(0)
        val maxFret = minFret + 4
        val idealCenter = rootFret + 1.5

        // Collect 2 full octaves (15 notes: root to root+24)
        val targetCount = if (startString == 5) 15 else 13
        val scalePitches = collectScalePitches(mode, root, startMidi, targetCount)

        val notes = mutableListOf<TabNote>()
        var currentString = startString

        for ((idx, midi) in scalePitches.withIndex()) {
            var chosenString = currentString
            var bestScore = Double.MAX_VALUE

            // Search from currentString down to string 0 (monotonically moving to thinner strings)
            for (s in currentString downTo 0) {
                val fret = midi - OPEN_STRING_MIDI[s]
                if (fret in 0..24) {
                    val inBox = fret in minFret..maxFret
                    val distancePenalty = kotlin.math.abs(fret - idealCenter)
                    val outOfBoxPenalty = if (inBox) 0.0 else 25.0 + kotlin.math.abs(fret - idealCenter)
                    // Small preference for staying on currentString if <=3 notes already, or advancing smoothly
                    val notesOnS = notes.count { it.stringIndex == s }
                    val crowdingPenalty = if (notesOnS >= 3) 40.0 else 0.0
                    val score = outOfBoxPenalty + distancePenalty + crowdingPenalty
                    if (score < bestScore) {
                        bestScore = score
                        chosenString = s
                    }
                }
            }

            currentString = chosenString
            val fret = midi - OPEN_STRING_MIDI[chosenString]
            notes.add(buildTabNote(idx, chosenString, fret, midi, mode, root))
        }
        return notes
    }

    private fun collectScalePitches(
        mode: GuitarMode,
        root: NoteName,
        startMidi: Int,
        count: Int
    ): List<Int> {
        val result = ArrayList<Int>(count)
        var octaveOffset = 0
        while (result.size < count) {
            for (semi in mode.semitones) {
                if (result.size >= count) break
                val pitch = startMidi + octaveOffset + semi
                result.add(pitch)
            }
            octaveOffset += 12
        }
        return result
    }

    private fun buildTabNote(
        stepIndex: Int,
        stringIndex: Int,
        fret: Int,
        midiPitch: Int,
        mode: GuitarMode,
        root: NoteName
    ): TabNote {
        val interval = ((midiPitch % 12) - root.pitchClass + 12) % 12
        val degIdx = mode.semitones.indexOf(interval)
        val degreeLabel = if (degIdx >= 0) mode.degreeLabels[degIdx] else "?"
        val noteName = NoteName.fromPitchClass(midiPitch)
        return TabNote(
            stepIndex = stepIndex,
            stringIndex = stringIndex,
            fret = fret,
            midiPitch = midiPitch,
            degreeLabel = degreeLabel,
            noteName = noteName,
            isRoot = interval == 0,
            isCharacteristic = interval in mode.characteristicSemitones
        )
    }

    /**
     * Returns all fret positions (0..maxFret) on every string belonging to the mode.
     */
    fun getFretboardMap(
        mode: GuitarMode,
        root: NoteName,
        maxFret: Int = 15
    ): Map<Pair<Int, Int>, TabNote> {
        val map = mutableMapOf<Pair<Int, Int>, TabNote>()
        for (stringIdx in 0..5) {
            for (fret in 0..maxFret) {
                val midi = OPEN_STRING_MIDI[stringIdx] + fret
                val interval = ((midi % 12) - root.pitchClass + 12) % 12
                if (interval in mode.semitones) {
                    map[stringIdx to fret] = buildTabNote(
                        stepIndex = -1,
                        stringIndex = stringIdx,
                        fret = fret,
                        midiPitch = midi,
                        mode = mode,
                        root = root
                    )
                }
            }
        }
        return map
    }

    /**
     * Generates a 2-note guitar tablature illustrating the selected interval from [root]:
     * 1: Root note (1)
     * 2: Interval target note
     */
    fun generateIntervalTab(
        interval: GuitarInterval,
        root: NoteName
    ): List<TabNote> {
        val rawFret6 = ((root.pitchClass - (OPEN_STRING_MIDI[5] % 12)) + 12) % 12

        val rootString: Int
        val rootFret: Int
        val targetString: Int
        val targetFret: Int

        when (interval.semitones) {
            0 -> {
                if (rawFret6 >= 5) {
                    rootString = 5
                    rootFret = rawFret6
                } else {
                    rootString = 4
                    rootFret = ((root.pitchClass - (OPEN_STRING_MIDI[4] % 12)) + 12) % 12
                }
                targetString = rootString - 1
                targetFret = rootFret - 5
            }
            1, 2 -> {
                rootString = 5
                rootFret = rawFret6
                targetString = 5
                targetFret = rawFret6 + interval.semitones
            }
            else -> {
                rootString = 5
                rootFret = rawFret6
                val rootMidi = OPEN_STRING_MIDI[rootString] + rootFret
                val targetMidi = rootMidi + interval.semitones
                targetString = pickCompactTargetString(
                    rootString = rootString,
                    rootFret = rootFret,
                    targetMidi = targetMidi,
                    preferCrossString = true
                )
                targetFret = targetMidi - OPEN_STRING_MIDI[targetString]
            }
        }

        val rootMidi = OPEN_STRING_MIDI[rootString] + rootFret
        val targetMidi = OPEN_STRING_MIDI[targetString] + targetFret
        val targetNoteName = NoteName.fromPitchClass(targetMidi)

        return listOf(
            TabNote(
                stepIndex = 0,
                stringIndex = rootString,
                fret = rootFret,
                midiPitch = rootMidi,
                degreeLabel = "1",
                noteName = root,
                isRoot = true,
                isCharacteristic = false
            ),
            TabNote(
                stepIndex = 1,
                stringIndex = targetString,
                fret = targetFret,
                midiPitch = targetMidi,
                degreeLabel = interval.degreeCode,
                noteName = targetNoteName,
                isRoot = false,
                isCharacteristic = true
            )
        )
    }

    private fun pickCompactTargetString(
        rootString: Int,
        rootFret: Int,
        targetMidi: Int,
        preferCrossString: Boolean
    ): Int {
        var bestString = rootString
        var bestScore = Double.MAX_VALUE
        for (s in rootString downTo 0) {
            val fret = targetMidi - OPEN_STRING_MIDI[s]
            if (fret in 0..24) {
                val dist = kotlin.math.abs(fret - rootFret).toDouble()
                val sameStringPenalty = if (preferCrossString && s == rootString) 10.0 else 0.0
                val tooFarUpPenalty = if (rootString - s > 2) 4.0 else 0.0
                val score = dist + sameStringPenalty + tooFarUpPenalty
                if (score < bestScore) {
                    bestScore = score
                    bestString = s
                }
            }
        }
        return bestString
    }
}
