package com.example

import com.example.model.DictationDifficulty
import com.example.model.DictationExercise
import com.example.model.RhythmPatternCatalog
import com.example.model.RhythmSymbol
import com.example.model.RhythmTimeSignature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmDictationTest {

    @Test
    fun `random generated dictation patterns match meter beats and palette across all meters and difficulties`() {
        val random = kotlin.random.Random(42)
        RhythmTimeSignature.entries.forEach { ts ->
            DictationDifficulty.entries.forEach { diff ->
                val palette = RhythmPatternCatalog.paletteForDifficulty(diff, ts).toSet()
                val generatedSet = mutableSetOf<List<RhythmSymbol>>()
                var prev: List<RhythmSymbol>? = null
                repeat(25) {
                    val pattern = RhythmPatternCatalog.generateRandomPattern(
                        difficulty = diff,
                        timeSignature = ts,
                        excludePattern = prev,
                        random = random
                    )
                    assertTrue("Pattern for $ts / $diff must not be empty", pattern.isNotEmpty())
                    val sum = pattern.sumOf { it.beats }
                    assertEquals(
                        "Generated pattern in $ts / $diff must sum to ${ts.measureBeats} beats",
                        ts.measureBeats,
                        sum,
                        0.001
                    )
                    pattern.forEach { sym ->
                        assertTrue(
                            "Symbol $sym in $ts / $diff must exist in difficulty palette",
                            sym in palette
                        )
                    }
                    generatedSet.add(pattern)
                    prev = pattern
                }
                assertTrue(
                    "Meter $ts / $diff should generate multiple random variations (got ${generatedSet.size})",
                    generatedSet.size >= 3
                )
            }
        }
    }

    @Test
    fun `unseen dictation generator produces zero duplicate normalized patterns`() {
        val random = kotlin.random.Random(123)
        RhythmTimeSignature.entries.forEach { ts ->
            DictationDifficulty.entries.forEach { diff ->
                val seen = mutableSetOf<List<RhythmSymbol>>()
                var count = 0
                while (count < 30) {
                    val pattern = RhythmPatternCatalog.tryGenerateUnseenPattern(
                        difficulty = diff,
                        timeSignature = ts,
                        excludeNormalized = seen,
                        random = random
                    ) ?: break
                    val normalized = RhythmPatternCatalog.normalizeEquivalent(pattern)
                    assertTrue(
                        "Pattern $pattern repeated for $ts / $diff",
                        seen.add(normalized)
                    )
                    count++
                }
                val expectedMin = if (ts == RhythmTimeSignature.TWO_FOUR && diff == DictationDifficulty.BASIC) 4 else 8
                assertTrue(
                    "Expected at least $expectedMin unique patterns for $ts / $diff, got ${seen.size}",
                    seen.size >= expectedMin
                )
            }
        }
    }

    @Test
    fun `dictation exercise completes accurately in non-4-4 meters like 6-8 and 5-4`() {
        val ex68 = DictationExercise(
            id = "test_6_8",
            difficulty = DictationDifficulty.BASIC,
            timeSignature = RhythmTimeSignature.SIX_EIGHT,
            pattern = listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH),
            userPattern = listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH)
        )
        assertEquals(3.0, ex68.targetBeats, 0.001)
        assertEquals(3.0, ex68.usedBeats, 0.001)
        assertTrue(ex68.isMeasureComplete)

        val ex54 = DictationExercise(
            id = "test_5_4",
            difficulty = DictationDifficulty.INTERMEDIATE,
            timeSignature = RhythmTimeSignature.FIVE_FOUR,
            pattern = listOf(RhythmSymbol.HALF, RhythmSymbol.QUARTER, RhythmSymbol.QUARTER, RhythmSymbol.QUARTER),
            userPattern = listOf(RhythmSymbol.HALF, RhythmSymbol.QUARTER)
        )
        assertEquals(5.0, ex54.targetBeats, 0.001)
        assertEquals(2.0, ex54.remainingBeats, 0.001)
        assertFalse(ex54.isMeasureComplete)
    }

    @Test
    fun `equivalent syncopation spelling matches single syncopation group`() {
        val a = listOf(RhythmSymbol.SYNCOPATION_EIGHTH, RhythmSymbol.HALF)
        val b = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH, RhythmSymbol.HALF)
        assertTrue(RhythmPatternCatalog.areEquivalent(a, b))
    }

    @Test
    fun `every rhythm symbol demo bar sums to exactly 4 beats`() {
        RhythmSymbol.entries.forEach { symbol ->
            val bar = symbol.demoBarPattern()
            val sum = bar.sumOf { it.beats }
            assertEquals(
                "Demo bar for $symbol must sum to 4.0 beats",
                4.0,
                sum,
                0.001
            )
        }
    }

    @Test
    fun `dictation exercise tracks remaining beats and measure completion accurately`() {
        val target = listOf(RhythmSymbol.HALF, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER)
        var ex = DictationExercise(
            id = "test_1",
            difficulty = DictationDifficulty.INTERMEDIATE,
            pattern = target
        )
        assertEquals(4.0, ex.remainingBeats, 0.001)
        assertFalse(ex.isMeasureComplete)

        ex = ex.copy(userPattern = listOf(RhythmSymbol.HALF, RhythmSymbol.EIGHTH))
        assertEquals(2.5, ex.usedBeats, 0.001)
        assertEquals(1.5, ex.remainingBeats, 0.001)
        assertFalse(ex.isMeasureComplete)

        ex = ex.copy(userPattern = target)
        assertEquals(4.0, ex.usedBeats, 0.001)
        assertEquals(0.0, ex.remainingBeats, 0.001)
        assertTrue(ex.isMeasureComplete)
        assertFalse(ex.isRevealed)

        val revealed = ex.copy(isRevealed = true)
        assertTrue(revealed.isRevealed)
        assertFalse(revealed.isChecked)
    }
}
