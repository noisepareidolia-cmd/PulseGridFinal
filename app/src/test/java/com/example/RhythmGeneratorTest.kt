package com.example

import com.example.model.BarPattern
import com.example.model.ComplexityLevel
import com.example.model.DrumVoice
import com.example.model.GrooveStyle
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
      )
    assertEquals(BarPattern.BARS_PER_SEQUENCE, sequence.bars.size)
    sequence.bars.forEachIndexed { index, bar ->
      assertEquals(index, bar.barIndex)
      assertEquals(customMeters[index], bar.timeSignature)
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
          .generateFourBarSequence(GrooveStyle.METAL, ComplexityLevel.SIMPLE, id.toLong())
          .bars
          .sumOf { bar -> bar.steps.sumOf { it.size } }
      }
    val complexHits =
      (1..12).sumOf { id ->
        complexGen
          .generateFourBarSequence(GrooveStyle.METAL, ComplexityLevel.COMPLEX, id.toLong())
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
      generator.generateBar(1, TimeSignature.NINE_EIGHT, GrooveStyle.POLYRHYTHM, ComplexityLevel.COMPLEX)
    seq = seq.addBar(addedBar)
    assertEquals(2, seq.bars.size)
    assertEquals(1, seq.bars[1].barIndex)
    assertEquals(TimeSignature.NINE_EIGHT, seq.bars[1].timeSignature)
    assertEquals(18, seq.bars[1].steps.size)
  }
}
