package com.example

import com.example.data.GuitarModeCatalog
import com.example.model.NoteName
import com.example.model.TabPositionType
import com.example.theory.TablatureGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TablatureGeneratorTest {

    @Test
    fun catalogHasAll30ModesWithValid7NoteSemitones() {
        assertEquals(30, GuitarModeCatalog.allModes.size)
        for (mode in GuitarModeCatalog.allModes) {
            assertEquals("Mode ${mode.id} must have 7 semitones", 7, mode.semitones.size)
            assertEquals("Mode ${mode.id} must start on root 0", 0, mode.semitones.first())
            assertEquals("Mode ${mode.id} must have 7 degree labels", 7, mode.degreeLabels.size)
            assertTrue("Mode ${mode.id} summary must not be blank", mode.constructionSummary.isNotBlank())
        }
    }

    @Test
    fun tablatureGeneratorProducesValidPlayableFretsForAllModesRootsAndPositions() {
        for (mode in GuitarModeCatalog.allModes) {
            for (root in NoteName.entries) {
                for (position in TabPositionType.entries) {
                    val notes = TablatureGenerator.generateTab(
                        mode = mode,
                        root = root,
                        position = position,
                        includeDescending = false
                    )
                    assertTrue(
                        "Empty tab for ${mode.id} ${root.shortLabel} $position",
                        notes.isNotEmpty()
                    )
                    assertTrue(
                        "First note must be root for ${mode.id} ${root.shortLabel} $position",
                        notes.first().isRoot
                    )
                    for (note in notes) {
                        assertTrue(
                            "Invalid fret ${note.fret} for ${mode.id} ${root.shortLabel} $position",
                            note.fret in 0..24
                        )
                        assertTrue(
                            "Invalid string ${note.stringIndex}",
                            note.stringIndex in 0..5
                        )
                        val interval = ((note.midiPitch % 12) - root.pitchClass + 12) % 12
                        assertTrue(
                            "Pitch class interval $interval not in ${mode.id}",
                            interval in mode.semitones
                        )
                    }
                }
            }
        }
    }

    @Test
    fun intervalTabGeneratorProducesValidFretsAndExactSemitones() {
        for (interval in com.example.model.GuitarInterval.entries) {
            for (root in NoteName.entries) {
                val notes = TablatureGenerator.generateIntervalTab(interval, root)
                assertEquals("Interval tab should contain 2 notes", 2, notes.size)
                notes.forEach { note ->
                    assertTrue("Invalid fret ${note.fret} for $interval / $root", note.fret in 0..24)
                    assertTrue("Invalid string ${note.stringIndex}", note.stringIndex in 0..5)
                }
                val low = notes[0]
                val high = notes[1]
                assertTrue("First note must be root", low.isRoot)
                assertTrue("Second note must be characteristic interval target", high.isCharacteristic)
                assertEquals(
                    "Interval tab for $interval / $root must span exact semitones",
                    interval.semitones,
                    high.midiPitch - low.midiPitch
                )
            }
        }
    }
}
