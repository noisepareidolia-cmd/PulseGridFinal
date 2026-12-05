package com.example.rhythm

import com.example.model.BarPattern
import com.example.model.ComplexityLevel
import com.example.model.DrumVoice
import com.example.model.GrooveStyle
import com.example.model.RhythmSequence
import com.example.model.TimeSignature
import kotlin.random.Random

class RhythmGenerator(private val random: Random = Random.Default) {

  private val concreteStyles = listOf(
    GrooveStyle.HIP_HOP,
    GrooveStyle.JAZZ,
    GrooveStyle.PUNK_ROCK,
    GrooveStyle.METAL,
    GrooveStyle.PROGRESSIVE,
    GrooveStyle.MATH_ROCK,
    GrooveStyle.POLYRHYTHM,
  )

  private val concreteComplexities = listOf(
    ComplexityLevel.SIMPLE,
    ComplexityLevel.MODERATE,
    ComplexityLevel.COMPLEX,
  )

  fun generateFourBarSequence(
    style: GrooveStyle,
    complexity: ComplexityLevel,
    sequenceId: Long,
    barTimeSignatures: List<TimeSignature> = List(BarPattern.MAX_BARS) { TimeSignature.FOUR_FOUR },
    randomizeMeters: Boolean = false,
  ): RhythmSequence {
    val activeStyle = resolveStyle(style)
    val activeComplexity = resolveComplexity(complexity)

    val barCount = barTimeSignatures.size.coerceIn(BarPattern.MIN_BARS, BarPattern.MAX_BARS)
    val meters =
      if (randomizeMeters) pickMixedMeters(barCount)
      else barTimeSignatures.take(barCount)

    val bar0 = generateBar(0, meters[0], activeStyle, activeComplexity, isFillBar = (barCount == 1))
    val bars = mutableListOf(bar0)

    for (idx in 1 until barCount) {
      val isLastBar = (idx == barCount - 1) && barCount > 1
      val meter = meters[idx]
      val bar =
        when {
          isLastBar -> generateBar(idx, meter, activeStyle, activeComplexity, isFillBar = true)
          activeStyle == GrooveStyle.POLYRHYTHM || activeStyle == GrooveStyle.MATH_ROCK ->
            generateBar(idx, meter, activeStyle, activeComplexity, isFillBar = false)
          meter == meters[0] -> {
            val variation =
              when (activeComplexity) {
                ComplexityLevel.SIMPLE -> 0.14f
                ComplexityLevel.MODERATE -> if (idx == 1) 0.24f else 0.18f
                ComplexityLevel.COMPLEX, ComplexityLevel.RANDOM -> 0.34f
              }
            BarPattern(
              idx,
              meter,
              mutateBarSteps(bar0.steps, meter, activeStyle, activeComplexity, variation),
            )
          }
          else -> generateBar(idx, meter, activeStyle, activeComplexity, isFillBar = false)
        }
      bars += bar
    }

    return RhythmSequence(
      id = sequenceId,
      bars = bars,
      style = activeStyle,
      complexity = activeComplexity,
    )
  }

  fun generateBar(
    barIndex: Int,
    timeSignature: TimeSignature,
    style: GrooveStyle,
    complexity: ComplexityLevel,
    isFillBar: Boolean = (barIndex == 3),
  ): BarPattern {
    val activeStyle = resolveStyle(style)
    val activeComplexity = resolveComplexity(complexity)

    if (activeStyle == GrooveStyle.POLYRHYTHM) {
      return generatePolyrhythmBar(barIndex, timeSignature, activeComplexity, isFillBar)
    }

    val totalSteps = timeSignature.totalSteps
    val kickProbs = kickProbabilities(timeSignature, activeStyle, activeComplexity)
    val snareProbs = snareProbabilities(timeSignature, activeStyle, activeComplexity)
    val hatProbs = hatProbabilities(timeSignature, activeStyle, activeComplexity)

    val steps = List(totalSteps) { step ->
      val voices = mutableSetOf<DrumVoice>()

      var kickChance = (kickProbs[step] * activeComplexity.kickScale).coerceIn(0f, 0.98f)
      var snareChance = (snareProbs[step] * activeComplexity.snareScale).coerceIn(0f, 0.98f)
      var hatChance = (hatProbs[step] * activeComplexity.hatScale).coerceIn(0f, 0.98f)

      if (activeStyle == GrooveStyle.METAL && activeComplexity == ComplexityLevel.COMPLEX) {
        if (step % 2 == 1 && random.nextFloat() < 0.38f) {
          kickChance = (kickChance + 0.38f).coerceAtMost(0.92f)
        }
      }

      if (activeStyle == GrooveStyle.MATH_ROCK && step % timeSignature.stepsPerBeat != 0) {
        if (random.nextFloat() < 0.18f + activeComplexity.syncopationBoost) {
          kickChance = (kickChance + 0.25f).coerceAtMost(0.85f)
        }
      }

      val fillStart = (totalSteps * 5) / 8
      if (isFillBar && step >= fillStart) {
        val fillBoost =
          when (activeComplexity) {
            ComplexityLevel.SIMPLE -> 0.16f
            ComplexityLevel.MODERATE -> 0.30f
            ComplexityLevel.COMPLEX, ComplexityLevel.RANDOM -> 0.44f
          }
        snareChance = when {
          step == totalSteps - timeSignature.stepsPerBeat -> 0.88f
          step % 2 == 0 -> (snareChance + fillBoost).coerceAtMost(0.88f)
          else -> (snareChance + fillBoost * 0.8f).coerceAtMost(0.80f)
        }
        hatChance = (hatChance * 0.6f).coerceAtLeast(0.15f)
      }

      if (random.nextFloat() < kickChance) voices += DrumVoice.KICK
      if (random.nextFloat() < snareChance) voices += DrumVoice.SNARE
      if (random.nextFloat() < hatChance) voices += DrumVoice.HI_HAT

      if (step == 0 && (barIndex == 0 || timeSignature != TimeSignature.FOUR_FOUR)) {
        if (activeStyle != GrooveStyle.MATH_ROCK || random.nextFloat() < 0.88f) {
          voices += DrumVoice.KICK
        }
        if (activeStyle != GrooveStyle.JAZZ || random.nextFloat() < 0.7f) {
          voices += DrumVoice.HI_HAT
        }
      }

      val allowUnison =
        activeStyle == GrooveStyle.METAL ||
          activeStyle == GrooveStyle.PUNK_ROCK ||
          activeStyle == GrooveStyle.MATH_ROCK
      if (!allowUnison && DrumVoice.KICK in voices && DrumVoice.SNARE in voices && step % timeSignature.stepsPerBeat != 0) {
        if (random.nextFloat() < 0.72f) voices -= DrumVoice.KICK
      }

      voices.toSet()
    }

    return BarPattern(barIndex = barIndex, timeSignature = timeSignature, steps = steps)
  }

  private fun generatePolyrhythmBar(
    barIndex: Int,
    timeSignature: TimeSignature,
    complexity: ComplexityLevel,
    isFillBar: Boolean,
  ): BarPattern {
    val totalSteps = timeSignature.totalSteps
    val kickCycles = listOf(3, 5, 6, 7).filter { it < totalSteps }
    val snareCycles = listOf(5, 6, 7, 4).filter { it < totalSteps }
    val kickPeriod = kickCycles[random.nextInt(kickCycles.size)]
    val snareCandidates = snareCycles.filter { it != kickPeriod }.ifEmpty { snareCycles }
    val snarePeriod = snareCandidates[random.nextInt(snareCandidates.size)]
    val snareOffset = (barIndex + 2) % snarePeriod
    val hatPeriod =
      when (complexity) {
        ComplexityLevel.SIMPLE -> timeSignature.stepsPerBeat
        ComplexityLevel.MODERATE -> if (totalSteps >= 12) 3 else 2
        ComplexityLevel.COMPLEX, ComplexityLevel.RANDOM -> listOf(2, 3, 5).random(random)
      }

    val steps = List(totalSteps) { step ->
      val voices = mutableSetOf<DrumVoice>()
      val globalStep = barIndex * totalSteps + step

      if (step == 0 || globalStep % kickPeriod == 0) {
        voices += DrumVoice.KICK
      } else if (complexity == ComplexityLevel.COMPLEX && (globalStep + 1) % kickPeriod == 0 && random.nextFloat() < 0.28f) {
        voices += DrumVoice.KICK
      }

      if ((globalStep + snareOffset) % snarePeriod == 0) {
        voices += DrumVoice.SNARE
      } else if (isFillBar && step >= (totalSteps * 3) / 4 && step % 2 == 0 && random.nextFloat() < 0.55f) {
        voices += DrumVoice.SNARE
      } else if (complexity == ComplexityLevel.COMPLEX && step % timeSignature.stepsPerBeat == 2 && random.nextFloat() < 0.22f) {
        voices += DrumVoice.SNARE
      }

      if (step % hatPeriod == 0 || (complexity != ComplexityLevel.SIMPLE && step % timeSignature.stepsPerBeat == 0 && random.nextFloat() < 0.45f)) {
        voices += DrumVoice.HI_HAT
      }

      voices.toSet()
    }

    return BarPattern(barIndex = barIndex, timeSignature = timeSignature, steps = steps)
  }

  private fun resolveStyle(style: GrooveStyle): GrooveStyle =
    if (style == GrooveStyle.AUTO_MIX) concreteStyles[random.nextInt(concreteStyles.size)]
    else style

  private fun resolveComplexity(complexity: ComplexityLevel): ComplexityLevel =
    if (complexity == ComplexityLevel.RANDOM) concreteComplexities[random.nextInt(concreteComplexities.size)]
    else complexity

  private fun pickMixedMeters(count: Int): List<TimeSignature> {
    val all = TimeSignature.entries
    val picked = MutableList(count) { all[random.nextInt(all.size)] }
    if (count > 1 && picked.distinct().size == 1) {
      val alternatives = all.filter { it != picked[0] }
      picked[random.nextInt(count)] = alternatives[random.nextInt(alternatives.size)]
    }
    return picked
  }

  private fun mutateBarSteps(
    source: List<Set<DrumVoice>>,
    timeSignature: TimeSignature,
    style: GrooveStyle,
    complexity: ComplexityLevel,
    variationAmount: Float,
  ): List<Set<DrumVoice>> {
    val kickProbs = kickProbabilities(timeSignature, style, complexity)
    val snareProbs = snareProbabilities(timeSignature, style, complexity)
    val hatProbs = hatProbabilities(timeSignature, style, complexity)

    return source.mapIndexed { step, existing ->
      val voices = existing.toMutableSet()
      val isStrongSnare = isBackbeatStep(timeSignature, step)

      if (step == 0 && random.nextFloat() < 0.88f) {
        voices += DrumVoice.KICK
      } else if (!isStrongSnare && random.nextFloat() < variationAmount) {
        if (random.nextFloat() < kickProbs[step] * complexity.kickScale) {
          voices += DrumVoice.KICK
        } else if (random.nextFloat() < 0.45f) {
          voices -= DrumVoice.KICK
        }
      }

      if (step % 2 == 1 && random.nextFloat() < variationAmount) {
        if (random.nextFloat() < hatProbs[step] * complexity.hatScale) {
          voices += DrumVoice.HI_HAT
        } else {
          voices -= DrumVoice.HI_HAT
        }
      }

      if (!isStrongSnare && random.nextFloat() < variationAmount * 0.65f) {
        if (random.nextFloat() < snareProbs[step] * complexity.snareScale) {
          voices += DrumVoice.SNARE
        } else {
          voices -= DrumVoice.SNARE
        }
      }

      voices.toSet()
    }
  }

  private fun isBackbeatStep(timeSignature: TimeSignature, step: Int): Boolean =
    when (timeSignature) {
      TimeSignature.TWO_FOUR -> step == 4
      TimeSignature.THREE_FOUR -> step == 4 || step == 8
      TimeSignature.FOUR_FOUR -> step == 4 || step == 12
      TimeSignature.FIVE_FOUR -> step == 4 || step == 12 || step == 16
      TimeSignature.FIVE_EIGHT -> step == 4 || step == 6
      TimeSignature.SIX_EIGHT -> step == 6
      TimeSignature.SEVEN_EIGHT -> step == 4 || step == 10
      TimeSignature.NINE_EIGHT -> step == 6 || step == 12
    }

  private fun kickProbabilities(
    timeSignature: TimeSignature,
    style: GrooveStyle,
    complexity: ComplexityLevel,
  ): FloatArray {
    val total = timeSignature.totalSteps
    val spb = timeSignature.stepsPerBeat
    val sync = complexity.syncopationBoost

    if (timeSignature == TimeSignature.FOUR_FOUR) {
      return when (style) {
        GrooveStyle.HIP_HOP ->
          floatArrayOf(0.96f, 0.04f, 0.14f, 0.42f + sync, 0.04f, 0.08f, 0.34f, 0.48f, 0.30f, 0.14f, 0.68f, 0.28f + sync, 0.04f, 0.10f, 0.40f, 0.22f)
        GrooveStyle.JAZZ ->
          floatArrayOf(0.76f, 0.04f, 0.18f, 0.26f + sync, 0.16f, 0.06f, 0.22f, 0.32f, 0.44f, 0.06f, 0.28f, 0.24f, 0.18f, 0.08f, 0.26f, 0.30f + sync)
        GrooveStyle.PUNK_ROCK ->
          floatArrayOf(0.98f, 0.04f, 0.22f, 0.12f, 0.06f, 0.08f, 0.72f, 0.20f, 0.88f, 0.06f, 0.56f, 0.14f, 0.06f, 0.08f, 0.58f, 0.18f)
        GrooveStyle.METAL ->
          floatArrayOf(0.98f, 0.45f + sync, 0.62f, 0.42f + sync, 0.25f, 0.35f, 0.74f, 0.48f + sync, 0.92f, 0.46f + sync, 0.65f, 0.40f, 0.22f, 0.34f, 0.68f, 0.45f + sync)
        GrooveStyle.PROGRESSIVE ->
          floatArrayOf(0.95f, 0.06f, 0.16f, 0.68f, 0.08f, 0.14f, 0.72f, 0.20f, 0.24f, 0.58f, 0.18f, 0.30f, 0.56f, 0.12f, 0.42f, 0.26f)
        GrooveStyle.MATH_ROCK ->
          floatArrayOf(0.84f, 0.18f, 0.48f, 0.28f + sync, 0.12f, 0.44f, 0.22f, 0.52f, 0.26f, 0.42f, 0.58f, 0.18f, 0.16f, 0.46f, 0.28f, 0.48f)
        GrooveStyle.POLYRHYTHM, GrooveStyle.AUTO_MIX ->
          floatArrayOf(0.95f, 0.08f, 0.28f, 0.36f, 0.05f, 0.12f, 0.42f, 0.30f, 0.58f, 0.16f, 0.62f, 0.25f, 0.05f, 0.15f, 0.38f, 0.22f)
      }
    }

    return FloatArray(total) { step ->
      val isDownbeat = step == 0
      val isBeat = step % spb == 0
      val isMidBar = step == total / 2 || (timeSignature == TimeSignature.SEVEN_EIGHT && step == 8) || (timeSignature == TimeSignature.FIVE_EIGHT && step == 6)
      when {
        isDownbeat -> if (style == GrooveStyle.JAZZ) 0.78f else 0.96f
        style == GrooveStyle.METAL -> if (step % 2 == 0) 0.66f else 0.36f + sync
        style == GrooveStyle.PUNK_ROCK -> if (isMidBar || step % 4 == 2) 0.64f else 0.16f
        style == GrooveStyle.JAZZ -> if (isBeat) 0.32f else 0.24f + sync * 0.5f
        style == GrooveStyle.HIP_HOP -> if (isMidBar) 0.58f else if (step % 2 == 1) 0.28f + sync else 0.16f
        style == GrooveStyle.PROGRESSIVE || style == GrooveStyle.MATH_ROCK ->
          if (step % 3 == 0) 0.62f else if (step % 2 == 1) 0.26f + sync else 0.18f
        else -> if (isMidBar) 0.65f else if (isBeat) 0.30f else 0.18f
      }
    }
  }

  private fun snareProbabilities(
    timeSignature: TimeSignature,
    style: GrooveStyle,
    complexity: ComplexityLevel,
  ): FloatArray {
    val total = timeSignature.totalSteps
    val sync = complexity.syncopationBoost

    if (timeSignature == TimeSignature.FOUR_FOUR) {
      return when (style) {
        GrooveStyle.HIP_HOP ->
          floatArrayOf(0.02f, 0.04f, 0.06f, 0.10f, 0.94f, 0.04f, 0.08f, 0.28f + sync, 0.04f, 0.22f + sync, 0.08f, 0.14f, 0.94f, 0.05f, 0.10f, 0.24f + sync)
        GrooveStyle.JAZZ ->
          floatArrayOf(0.05f, 0.06f, 0.16f, 0.28f + sync, 0.42f, 0.10f, 0.24f, 0.34f, 0.12f, 0.26f, 0.18f, 0.28f + sync, 0.46f, 0.10f, 0.22f, 0.30f)
        GrooveStyle.PUNK_ROCK ->
          floatArrayOf(0.02f, 0.02f, 0.06f, 0.08f, 0.96f, 0.04f, 0.10f, 0.16f, 0.04f, 0.06f, 0.12f, 0.12f, 0.96f, 0.06f, 0.18f, 0.26f + sync)
        GrooveStyle.METAL ->
          floatArrayOf(0.03f, 0.04f, 0.12f, 0.08f, 0.92f, 0.05f, 0.12f, 0.16f, 0.32f, 0.08f, 0.14f, 0.12f, 0.94f, 0.08f, 0.22f, 0.24f)
        GrooveStyle.PROGRESSIVE ->
          floatArrayOf(0.03f, 0.05f, 0.10f, 0.24f, 0.58f, 0.14f, 0.68f, 0.18f, 0.10f, 0.26f, 0.72f, 0.16f, 0.54f, 0.14f, 0.28f + sync, 0.22f)
        GrooveStyle.MATH_ROCK ->
          floatArrayOf(0.04f, 0.14f, 0.20f, 0.42f + sync, 0.72f, 0.18f, 0.28f, 0.44f, 0.14f, 0.34f, 0.24f, 0.46f, 0.76f, 0.16f, 0.32f, 0.38f + sync)
        GrooveStyle.POLYRHYTHM, GrooveStyle.AUTO_MIX ->
          floatArrayOf(0.02f, 0.05f, 0.08f, 0.12f, 0.92f, 0.06f, 0.12f, 0.34f, 0.05f, 0.26f, 0.08f, 0.18f, 0.92f, 0.06f, 0.14f, 0.32f)
      }
    }

    return FloatArray(total) { step ->
      val backbeat = isBackbeatStep(timeSignature, step)
      when {
        backbeat -> if (style == GrooveStyle.JAZZ) 0.48f else 0.88f
        style == GrooveStyle.JAZZ -> if (step % 2 == 1) 0.26f + sync else 0.14f
        style == GrooveStyle.MATH_ROCK || style == GrooveStyle.PROGRESSIVE ->
          if (step % 3 == 2) 0.34f + sync else 0.12f
        else -> if (step % 2 == 1) 0.14f + sync * 0.6f else 0.08f
      }
    }
  }

  private fun hatProbabilities(
    timeSignature: TimeSignature,
    style: GrooveStyle,
    complexity: ComplexityLevel,
  ): FloatArray {
    val total = timeSignature.totalSteps
    val spb = timeSignature.stepsPerBeat
    val sync = complexity.syncopationBoost

    return FloatArray(total) { step ->
      val isDownbeat = step % spb == 0
      val isEighth = step % 2 == 0
      when (style) {
        GrooveStyle.HIP_HOP ->
          when {
            isEighth -> 0.82f
            complexity == ComplexityLevel.COMPLEX -> 0.56f
            else -> 0.22f + sync
          }
        GrooveStyle.JAZZ ->
          when {
            isDownbeat -> 0.86f
            step % spb == spb - 1 -> 0.74f // spang-a-lang pickup
            step % spb == 2 -> 0.30f
            else -> 0.12f + sync * 0.5f
          }
        GrooveStyle.PUNK_ROCK -> if (isEighth) 0.94f else 0.18f
        GrooveStyle.METAL -> if (isEighth) 0.90f else 0.32f + sync
        GrooveStyle.PROGRESSIVE ->
          if (step % 3 == 0) 0.84f else if (isEighth) 0.58f else 0.24f + sync
        GrooveStyle.MATH_ROCK ->
          if (isDownbeat) 0.68f else if (step % 2 == 1) 0.42f + sync else 0.34f
        GrooveStyle.POLYRHYTHM, GrooveStyle.AUTO_MIX ->
          if (isEighth) 0.80f else 0.30f
      }
    }
  }
}
