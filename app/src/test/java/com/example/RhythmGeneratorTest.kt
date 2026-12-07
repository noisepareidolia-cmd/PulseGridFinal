package com.example

import com.example.model.AppLanguage
import com.example.model.BarPattern
import com.example.model.BarSubdivision
import com.example.model.ComplexityLevel
import com.example.model.DrumVoice
import com.example.model.GrooveStyle
import com.example.model.SubdivisionPreference
import com.example.model.TimeSignature
import com.example.rhythm.RhythmGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmGeneratorTest {

  @Test
  fun generatedSequenceHasFourBarsWithMatchingTimeSignatureStepCounts() {
    val generator = RhythmGenerator(Random(1234))
    val customMeters = listOf(
      TimeSignature.TWO_FOUR,
      TimeSignature.THREE_FOUR,
      TimeSignature.FIVE_EIGHT,
      TimeSignature.NINE_EIGHT,
    )
    val sequence =
      generator.generateFourBarSequence(
        style = GrooveStyle.HIP_HOP,
        complexity = ComplexityLevel.MODERATE,
        sequenceId = 1L,
        barTimeSignatures = customMeters,
        subdivisionPreference = SubdivisionPreference.STRAIGHT,
      )
    assertEquals(BarPattern.BARS_PER_SEQUENCE, sequence.bars.size)
    sequence.bars.forEachIndexed { index, bar ->
      assertEquals(index, bar.barIndex)
      assertEquals(customMeters[index], bar.timeSignature)
      assertEquals(BarSubdivision.STRAIGHT, bar.subdivision)
      assertEquals(customMeters[index].totalSteps, bar.steps.size)
    }
  }

  @Test
  fun randomizeMetersProducesVariedTimeSignaturesAcrossFourBars() {
    val generator = RhythmGenerator(Random(42))
    repeat(10) { idx ->
      val sequence =
        generator.generateFourBarSequence(
          style = GrooveStyle.PUNK_ROCK,
          complexity = ComplexityLevel.MODERATE,
          sequenceId = idx.toLong(),
          randomizeMeters = true,
        )
      val distinctMeters = sequence.bars.map { it.timeSignature }.distinct()
      assertTrue("Expected mixed meters across 4 bars", distinctMeters.size >= 2)
    }
  }

  @Test
  fun allConcreteStylesAndPolyrhythmGenerateNonEmptyDrumParts() {
    val generator = RhythmGenerator(Random(99))
    val styles =
      GrooveStyle.entries.filter { it != GrooveStyle.AUTO_MIX }
    styles.forEachIndexed { idx, style ->
      val sequence =
        generator.generateFourBarSequence(
          style = style,
          complexity = ComplexityLevel.MODERATE,
          sequenceId = idx.toLong(),
        )
      val allVoices = sequence.bars.flatMap { it.steps }.flatten().toSet()
      assertTrue("Style $style should produce Kick hits", DrumVoice.KICK in allVoices)
      assertTrue("Style $style should produce Snare hits", DrumVoice.SNARE in allVoices)
      assertTrue("Style $style should produce Hi-Hat hits", DrumVoice.HI_HAT in allVoices)
    }
  }

  @Test
  fun autoMixAndRandomComplexityResolveToConcreteValues() {
    val generator = RhythmGenerator(Random(123))
    val sequence =
      generator.generateFourBarSequence(
        style = GrooveStyle.AUTO_MIX,
        complexity = ComplexityLevel.RANDOM,
        sequenceId = 1L,
      )
    assertNotEquals(GrooveStyle.AUTO_MIX, sequence.style)
    assertNotEquals(ComplexityLevel.RANDOM, sequence.complexity)
  }

  @Test
  fun complexModeGeneratesMoreHitsThanSimpleMode() {
    val simpleGen = RhythmGenerator(Random(7))
    val complexGen = RhythmGenerator(Random(7))

    val simpleHits =
      (1..12).sumOf { id ->
        simpleGen
          .generateFourBarSequence(
            GrooveStyle.METAL,
            ComplexityLevel.SIMPLE,
            id.toLong(),
            subdivisionPreference = SubdivisionPreference.STRAIGHT,
          )
          .bars
          .sumOf { bar -> bar.steps.sumOf { it.size } }
      }
    val complexHits =
      (1..12).sumOf { id ->
        complexGen
          .generateFourBarSequence(
            GrooveStyle.METAL,
            ComplexityLevel.COMPLEX,
            id.toLong(),
            subdivisionPreference = SubdivisionPreference.STRAIGHT,
          )
          .bars
          .sumOf { bar -> bar.steps.sumOf { it.size } }
      }

    assertTrue("Expected complex ($complexHits) > simple ($simpleHits)", complexHits > simpleHits)
  }

  @Test
  fun replaceBarAndToggleStepPreserveOtherBars() {
    val generator = RhythmGenerator(Random(55))
    val original = generator.generateFourBarSequence(GrooveStyle.JAZZ, ComplexityLevel.MODERATE, 1L)
    val newBar1 =
      generator.generateBar(
        barIndex = 1,
        timeSignature = TimeSignature.SIX_EIGHT,
        style = GrooveStyle.PROGRESSIVE,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.STRAIGHT,
      )
    val replaced = original.replaceBar(1, newBar1)
    assertEquals(TimeSignature.SIX_EIGHT, replaced.bars[1].timeSignature)
    assertEquals(12, replaced.bars[1].steps.size)
    assertEquals(original.bars[0], replaced.bars[0])

    val wasActive = DrumVoice.SNARE in replaced.bars[2].steps[6]
    val toggled = replaced.toggleStep(barIndex = 2, stepIndex = 6, voice = DrumVoice.SNARE)
    assertEquals(!wasActive, DrumVoice.SNARE in toggled.bars[2].steps[6])
    assertNotEquals(replaced, toggled)
    assertFalse(
      DrumVoice.SNARE in replaced.bars[2].steps[6] && DrumVoice.SNARE in toggled.bars[2].steps[6]
    )
  }

  @Test
  fun removeBarAndAddBarReindexCleanlyWithMinimumOneBarFloor() {
    val generator = RhythmGenerator(Random(77))
    val customMeters = listOf(
      TimeSignature.TWO_FOUR,
      TimeSignature.THREE_FOUR,
      TimeSignature.FIVE_EIGHT,
      TimeSignature.SEVEN_EIGHT,
    )
    var seq =
      generator.generateFourBarSequence(
        style = GrooveStyle.MATH_ROCK,
        complexity = ComplexityLevel.MODERATE,
        sequenceId = 10L,
        barTimeSignatures = customMeters,
        subdivisionPreference = SubdivisionPreference.STRAIGHT,
      )

    seq = seq.removeBarAt(1)
    assertEquals(3, seq.bars.size)
    assertEquals(
      listOf(TimeSignature.TWO_FOUR, TimeSignature.FIVE_EIGHT, TimeSignature.SEVEN_EIGHT),
      seq.bars.map { it.timeSignature },
    )
    assertEquals(listOf(0, 1, 2), seq.bars.map { it.barIndex })

    seq = seq.removeBarAt(2).removeBarAt(1)
    assertEquals(1, seq.bars.size)
    assertEquals(TimeSignature.TWO_FOUR, seq.bars.first().timeSignature)
    assertEquals(1, seq.removeBarAt(0).bars.size)

    val addedBar =
      generator.generateBar(
        barIndex = 1,
        timeSignature = TimeSignature.NINE_EIGHT,
        style = GrooveStyle.POLYRHYTHM,
        complexity = ComplexityLevel.COMPLEX,
        subdivision = BarSubdivision.STRAIGHT,
      )
    seq = seq.addBar(addedBar)
    assertEquals(2, seq.bars.size)
    assertEquals(1, seq.bars[1].barIndex)
    assertEquals(TimeSignature.NINE_EIGHT, seq.bars[1].timeSignature)
    assertEquals(18, seq.bars[1].steps.size)
  }

  @Test
  fun tripletAndSextupletSubdivisionsGenerateExactStepCountsAndClickIntervals() {
    val generator = RhythmGenerator(Random(314))

    val fourFourTriplet =
      generator.generateBar(
        barIndex = 0,
        timeSignature = TimeSignature.FOUR_FOUR,
        style = GrooveStyle.JAZZ,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.TRIPLET,
      )
    assertEquals(BarSubdivision.TRIPLET, fourFourTriplet.subdivision)
    assertEquals(12, fourFourTriplet.steps.size)
    assertEquals(3, fourFourTriplet.stepsPerBeat)
    assertEquals(3, TimeSignature.FOUR_FOUR.clickStepIntervalFor(BarSubdivision.TRIPLET))

    val threeFourTriplet =
      generator.generateBar(
        barIndex = 1,
        timeSignature = TimeSignature.THREE_FOUR,
        style = GrooveStyle.HIP_HOP,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.TRIPLET,
      )
    assertEquals(9, threeFourTriplet.steps.size)

    val sixEightTriplet =
      generator.generateBar(
        barIndex = 2,
        timeSignature = TimeSignature.SIX_EIGHT,
        style = GrooveStyle.PROGRESSIVE,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.TRIPLET,
      )
    assertEquals(18, sixEightTriplet.steps.size)
    assertEquals(9, TimeSignature.SIX_EIGHT.clickStepIntervalFor(BarSubdivision.TRIPLET))

    val fourFourSextuplet =
      generator.generateBar(
        barIndex = 0,
        timeSignature = TimeSignature.FOUR_FOUR,
        style = GrooveStyle.METAL,
        complexity = ComplexityLevel.COMPLEX,
        subdivision = BarSubdivision.SEXTUPLET,
      )
    assertEquals(BarSubdivision.SEXTUPLET, fourFourSextuplet.subdivision)
    assertEquals(24, fourFourSextuplet.steps.size)
    assertEquals(6, fourFourSextuplet.stepsPerBeat)
    assertEquals(6, TimeSignature.FOUR_FOUR.clickStepIntervalFor(BarSubdivision.SEXTUPLET))
    val sextVoices = fourFourSextuplet.steps.flatten().toSet()
    assertTrue(DrumVoice.KICK in sextVoices)
    assertTrue(DrumVoice.SNARE in sextVoices)
    assertTrue(DrumVoice.HI_HAT in sextVoices)

    val threeFourSextuplet =
      generator.generateBar(
        barIndex = 1,
        timeSignature = TimeSignature.THREE_FOUR,
        style = GrooveStyle.HIP_HOP,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.SEXTUPLET,
      )
    assertEquals(18, threeFourSextuplet.steps.size)

    val fiveFourSextuplet =
      generator.generateBar(
        barIndex = 2,
        timeSignature = TimeSignature.FIVE_FOUR,
        style = GrooveStyle.MATH_ROCK,
        complexity = ComplexityLevel.MODERATE,
        subdivision = BarSubdivision.SEXTUPLET,
      )
    assertEquals(30, fiveFourSextuplet.steps.size)
  }

  @Test
  fun mixedSubdivisionPreferenceProducesTripletsAndSextupletsAcrossSequences() {
    val generator = RhythmGenerator(Random(2026))
    val seenSubdivisions = mutableSetOf<BarSubdivision>()
    repeat(12) { idx ->
      val sequence =
        generator.generateFourBarSequence(
          style = GrooveStyle.AUTO_MIX,
          complexity = ComplexityLevel.MODERATE,
          sequenceId = idx.toLong(),
          subdivisionPreference = SubdivisionPreference.MIXED,
        )
      seenSubdivisions += sequence.bars.map { it.subdivision }
    }
    assertTrue("Expected TRIPLET in mixed sequences", BarSubdivision.TRIPLET in seenSubdivisions)
    assertTrue("Expected SEXTUPLET in mixed sequences", BarSubdivision.SEXTUPLET in seenSubdivisions)
    assertTrue("Expected STRAIGHT in mixed sequences", BarSubdivision.STRAIGHT in seenSubdivisions)
  }

  @Test
  fun appLanguageResolutionAndEnumStringResourcesAreValid() {
    assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromCode(null))
    assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromCode("uk"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
    assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromCode("unknown"))

    assertEquals(GrooveStyle.entries.size, GrooveStyle.entries.map { it.labelRes }.distinct().size)
    assertEquals(ComplexityLevel.entries.size, ComplexityLevel.entries.map { it.labelRes }.distinct().size)
    assertEquals(BarSubdivision.entries.size, BarSubdivision.entries.map { it.labelRes }.distinct().size)
    assertEquals(SubdivisionPreference.entries.size, SubdivisionPreference.entries.map { it.labelRes }.distinct().size)

    assertEquals("Рівна (16)", BarSubdivision.STRAIGHT.label(AppLanguage.UKRAINIAN))
    assertEquals("Дуоль (2)", BarSubdivision.DUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Тріолі (3)", BarSubdivision.TRIPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Квартоль (4)", BarSubdivision.QUADRUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Квінтоль (5)", BarSubdivision.QUINTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Секстолі (6)", BarSubdivision.SEXTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Септоль (7)", BarSubdivision.SEPTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Октоль (8)", BarSubdivision.OCTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Straight (16)", BarSubdivision.STRAIGHT.label(AppLanguage.ENGLISH))
    assertEquals("Duplet (2)", BarSubdivision.DUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Triplets (3)", BarSubdivision.TRIPLET.label(AppLanguage.ENGLISH))
    assertEquals("Quadruplet (4)", BarSubdivision.QUADRUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Quintuplet (5)", BarSubdivision.QUINTUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Sextuplets (6)", BarSubdivision.SEXTUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Septuplet (7)", BarSubdivision.SEPTUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Octuplet (8)", BarSubdivision.OCTUPLET.label(AppLanguage.ENGLISH))
    assertEquals("Рівна", SubdivisionPreference.STRAIGHT.label(AppLanguage.UKRAINIAN))
    assertEquals("Дуоль", SubdivisionPreference.DUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Тріолі", SubdivisionPreference.TRIPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Квартоль", SubdivisionPreference.QUADRUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Квінтоль", SubdivisionPreference.QUINTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Секстолі", SubdivisionPreference.SEXTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Септоль", SubdivisionPreference.SEPTUPLET.label(AppLanguage.UKRAINIAN))
    assertEquals("Октоль", SubdivisionPreference.OCTUPLET.label(AppLanguage.UKRAINIAN))
  }

  @Test
  fun singleBarRandomizationPreservesNeighborBarsAndSelectedGrid() {
    val generator = RhythmGenerator(Random(909))
    val sequence =
      generator.generateFourBarSequence(
        style = GrooveStyle.PROGRESSIVE,
        complexity = ComplexityLevel.MODERATE,
        sequenceId = 4L,
        barTimeSignatures =
          listOf(
            TimeSignature.FOUR_FOUR,
            TimeSignature.FIVE_EIGHT,
            TimeSignature.THREE_FOUR,
            TimeSignature.SEVEN_EIGHT,
          ),
        barSubdivisions =
          listOf(
            BarSubdivision.STRAIGHT,
            BarSubdivision.TRIPLET,
            BarSubdivision.SEXTUPLET,
            BarSubdivision.STRAIGHT,
          ),
      )

    val targetBar = sequence.bars[2]
    val regeneratedBar =
      generator.generateBar(
        barIndex = targetBar.barIndex,
        timeSignature = targetBar.timeSignature,
        style = sequence.style,
        complexity = sequence.complexity,
        subdivision = targetBar.subdivision,
        isFillBar = false,
      )
    val updated = sequence.replaceBar(targetBar.barIndex, regeneratedBar)

    assertEquals(sequence.bars[0], updated.bars[0])
    assertEquals(sequence.bars[1], updated.bars[1])
    assertEquals(sequence.bars[3], updated.bars[3])
    assertEquals(TimeSignature.THREE_FOUR, updated.bars[2].timeSignature)
    assertEquals(BarSubdivision.SEXTUPLET, updated.bars[2].subdivision)
    assertEquals(18, updated.bars[2].steps.size)
  }

  @Test
  fun randomAllMixesMetersAndSubdivisionsEvenInSimpleComplexity() {
    val generator = RhythmGenerator(Random(515))
    repeat(10) { idx ->
      val sequence =
        generator.generateFourBarSequence(
          style = GrooveStyle.PUNK_ROCK,
          complexity = ComplexityLevel.SIMPLE,
          sequenceId = idx.toLong(),
          subdivisionPreference = SubdivisionPreference.MIXED,
          randomizeMeters = true,
        )
      assertTrue(
        "Expected mixed meters across 4 bars",
        sequence.bars.map { it.timeSignature }.distinct().size >= 2,
      )
      assertTrue(
        "Expected mixed subdivisions across 4 bars",
        sequence.bars.map { it.subdivision }.distinct().size >= 2,
      )
    }
  }

  @Test
  fun dupletQuadrupletQuintupletSeptupletOctupletGenerateExactStepCountsAndTiming() {
    val generator = RhythmGenerator(Random(777))
    val expectedFourFour =
      mapOf(
        BarSubdivision.DUPLET to Triple(2, 8, 2.0),
        BarSubdivision.QUADRUPLET to Triple(4, 16, 4.0),
        BarSubdivision.QUINTUPLET to Triple(5, 20, 5.0),
        BarSubdivision.SEPTUPLET to Triple(7, 28, 7.0),
        BarSubdivision.OCTUPLET to Triple(8, 32, 8.0),
      )

    expectedFourFour.forEach { (subdivision, expected) ->
      val (spb, totalSteps, spq) = expected
      val bar =
        generator.generateBar(
          barIndex = 0,
          timeSignature = TimeSignature.FOUR_FOUR,
          style = GrooveStyle.PROGRESSIVE,
          complexity = ComplexityLevel.MODERATE,
          subdivision = subdivision,
        )
      assertEquals(subdivision, bar.subdivision)
      assertEquals(spb, bar.stepsPerBeat)
      assertEquals(totalSteps, bar.steps.size)
      assertEquals(spb, TimeSignature.FOUR_FOUR.clickStepIntervalFor(subdivision))
      assertEquals(spq, TimeSignature.FOUR_FOUR.stepsPerQuarterFor(subdivision), 0.0001)
      val voices = bar.steps.flatten().toSet()
      assertTrue("Kick missing for $subdivision", DrumVoice.KICK in voices)
      assertTrue("Snare missing for $subdivision", DrumVoice.SNARE in voices)
      assertTrue("Hi-Hat missing for $subdivision", DrumVoice.HI_HAT in voices)
    }

    val expectedSixEight =
      mapOf(
        BarSubdivision.DUPLET to Triple(2, 12, 4.0),
        BarSubdivision.QUADRUPLET to Triple(4, 24, 8.0),
        BarSubdivision.QUINTUPLET to Triple(5, 30, 10.0),
        BarSubdivision.SEPTUPLET to Triple(7, 42, 14.0),
        BarSubdivision.OCTUPLET to Triple(8, 48, 16.0),
      )

    expectedSixEight.forEach { (subdivision, expected) ->
      val (spb, totalSteps, spq) = expected
      val bar =
        generator.generateBar(
          barIndex = 1,
          timeSignature = TimeSignature.SIX_EIGHT,
          style = GrooveStyle.MATH_ROCK,
          complexity = ComplexityLevel.COMPLEX,
          subdivision = subdivision,
        )
      assertEquals(spb, bar.stepsPerBeat)
      assertEquals(totalSteps, bar.steps.size)
      assertEquals(spb * 3, TimeSignature.SIX_EIGHT.clickStepIntervalFor(subdivision))
      assertEquals(spq, TimeSignature.SIX_EIGHT.stepsPerQuarterFor(subdivision), 0.0001)
    }

    val prefPairs =
      listOf(
        SubdivisionPreference.DUPLET to BarSubdivision.DUPLET,
        SubdivisionPreference.QUADRUPLET to BarSubdivision.QUADRUPLET,
        SubdivisionPreference.QUINTUPLET to BarSubdivision.QUINTUPLET,
        SubdivisionPreference.SEPTUPLET to BarSubdivision.SEPTUPLET,
        SubdivisionPreference.OCTUPLET to BarSubdivision.OCTUPLET,
      )
    prefPairs.forEachIndexed { idx, (pref, expectedSub) ->
      val seq =
        generator.generateFourBarSequence(
          style = GrooveStyle.HIP_HOP,
          complexity = ComplexityLevel.MODERATE,
          sequenceId = 100L + idx,
          subdivisionPreference = pref,
        )
      assertTrue("Expected all bars to use $expectedSub", seq.bars.all { it.subdivision == expectedSub })
    }
  }

  @Test
  fun crashHitsOnlyOnFirstStepOfEveryBarAcrossStylesMetersAndSubdivisions() {
    val generator = RhythmGenerator(Random(404))
    val styles = GrooveStyle.entries
    val meters = TimeSignature.entries
    val subdivisions = BarSubdivision.entries

    styles.forEachIndexed { idx, style ->
      val seq =
        generator.generateFourBarSequence(
          style = style,
          complexity = ComplexityLevel.RANDOM,
          sequenceId = 500L + idx,
          barTimeSignatures = listOf(meters[idx % meters.size], meters[(idx + 2) % meters.size], meters[(idx + 4) % meters.size], meters[(idx + 6) % meters.size]),
          subdivisionPreference = SubdivisionPreference.MIXED,
        )
      seq.bars.forEach { bar ->
        bar.steps.forEachIndexed { stepIdx, voices ->
          val isFirstHit = stepIdx == 0
          assertEquals(
            "Crash mismatch for $style ${bar.timeSignature} ${bar.subdivision} step=$stepIdx",
            isFirstHit,
            DrumVoice.CRASH in voices,
          )
        }
      }
    }

    subdivisions.forEach { sub ->
      val bar =
        generator.generateBar(
          barIndex = 0,
          timeSignature = TimeSignature.FIVE_EIGHT,
          style = GrooveStyle.PROGRESSIVE,
          complexity = ComplexityLevel.MODERATE,
          subdivision = sub,
        )
      bar.steps.forEachIndexed { stepIdx, voices ->
        assertEquals(stepIdx == 0, DrumVoice.CRASH in voices)
      }
    }
  }

  @Test
  fun independentBarStylesAndComplexitiesGenerateMatchingBarsAndIncludeBlues() {
    val generator = RhythmGenerator(Random(2027))
    val requestedStyles =
      listOf(
        GrooveStyle.PUNK_ROCK,
        GrooveStyle.PROGRESSIVE,
        GrooveStyle.JAZZ,
        GrooveStyle.BLUES,
      )
    val requestedComplexities =
      listOf(
        ComplexityLevel.SIMPLE,
        ComplexityLevel.MODERATE,
        ComplexityLevel.COMPLEX,
        ComplexityLevel.SIMPLE,
      )

    val sequence =
      generator.generateFourBarSequence(
        style = GrooveStyle.HIP_HOP,
        complexity = ComplexityLevel.MODERATE,
        sequenceId = 88L,
        barStyles = requestedStyles,
        barComplexities = requestedComplexities,
        subdivisionPreference = SubdivisionPreference.STRAIGHT,
      )

    assertEquals(requestedStyles, sequence.bars.map { it.style })
    assertEquals(requestedComplexities, sequence.bars.map { it.complexity })

    val secondBatchStyles =
      listOf(
        GrooveStyle.METAL,
        GrooveStyle.HIP_HOP,
        GrooveStyle.POLYRHYTHM,
        GrooveStyle.MATH_ROCK,
      )
    val secondSequence =
      generator.generateFourBarSequence(
        style = GrooveStyle.HIP_HOP,
        complexity = ComplexityLevel.COMPLEX,
        sequenceId = 89L,
        barStyles = secondBatchStyles,
        barComplexities = List(4) { ComplexityLevel.COMPLEX },
      )
    assertEquals(secondBatchStyles, secondSequence.bars.map { it.style })

    val viewModel = com.example.ui.RhythmViewModel()
    val originalBar1 = viewModel.uiState.value.currentSequence.bars[1]
    viewModel.setBarStyle(0, GrooveStyle.BLUES)
    viewModel.setBarComplexity(0, ComplexityLevel.SIMPLE)
    viewModel.setBarStyle(2, GrooveStyle.METAL)
    viewModel.setBarComplexity(2, ComplexityLevel.COMPLEX)

    val updatedState = viewModel.uiState.value
    assertEquals(GrooveStyle.BLUES, updatedState.barStyles[0])
    assertEquals(ComplexityLevel.SIMPLE, updatedState.barComplexities[0])
    assertEquals(GrooveStyle.BLUES, updatedState.currentSequence.bars[0].style)
    assertEquals(ComplexityLevel.SIMPLE, updatedState.currentSequence.bars[0].complexity)
    assertEquals(originalBar1, updatedState.currentSequence.bars[1])
    assertEquals(GrooveStyle.METAL, updatedState.barStyles[2])
    assertEquals(ComplexityLevel.COMPLEX, updatedState.barComplexities[2])
    assertEquals(GrooveStyle.METAL, updatedState.currentSequence.bars[2].style)
    assertEquals(ComplexityLevel.COMPLEX, updatedState.currentSequence.bars[2].complexity)
  }
}

