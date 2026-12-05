package com.example.model

enum class DrumVoice {
  KICK,
  SNARE,
  HI_HAT,
}

enum class TimeSignature(
  val label: String,
  val beats: Int,
  val stepsPerBeat: Int,
  val clickStepInterval: Int,
) {
  TWO_FOUR("2/4", beats = 2, stepsPerBeat = 4, clickStepInterval = 4),
  THREE_FOUR("3/4", beats = 3, stepsPerBeat = 4, clickStepInterval = 4),
  FOUR_FOUR("4/4", beats = 4, stepsPerBeat = 4, clickStepInterval = 4),
  FIVE_FOUR("5/4", beats = 5, stepsPerBeat = 4, clickStepInterval = 4),
  FIVE_EIGHT("5/8", beats = 5, stepsPerBeat = 2, clickStepInterval = 2),
  SIX_EIGHT("6/8", beats = 6, stepsPerBeat = 2, clickStepInterval = 6),
  SEVEN_EIGHT("7/8", beats = 7, stepsPerBeat = 2, clickStepInterval = 2),
  NINE_EIGHT("9/8", beats = 9, stepsPerBeat = 2, clickStepInterval = 6);

  val totalSteps: Int
    get() = beats * stepsPerBeat
}

enum class GrooveStyle(val displayName: String) {
  HIP_HOP("Хіп-хоп"),
  JAZZ("Джаз"),
  PUNK_ROCK("Панк-рок"),
  METAL("Метал"),
  PROGRESSIVE("Прогресив"),
  MATH_ROCK("Математика"),
  POLYRHYTHM("Поліритмія"),
  AUTO_MIX("Авто-мікс"),
}

enum class ComplexityLevel(
  val displayName: String,
  val kickScale: Float,
  val snareScale: Float,
  val hatScale: Float,
  val syncopationBoost: Float,
) {
  SIMPLE("Простий", kickScale = 0.72f, snareScale = 0.74f, hatScale = 0.74f, syncopationBoost = 0f),
  MODERATE("Середній", kickScale = 1.0f, snareScale = 1.0f, hatScale = 1.0f, syncopationBoost = 0.12f),
  COMPLEX("Складний", kickScale = 1.28f, snareScale = 1.30f, hatScale = 1.34f, syncopationBoost = 0.30f),
  RANDOM("Авто", kickScale = 1.0f, snareScale = 1.0f, hatScale = 1.0f, syncopationBoost = 0.14f),
}

data class BarPattern(
  val barIndex: Int,
  val timeSignature: TimeSignature = TimeSignature.FOUR_FOUR,
  val steps: List<Set<DrumVoice>>,
) {
  init {
    require(barIndex in 0 until MAX_BARS) { "barIndex must be 0..${MAX_BARS - 1}" }
    require(steps.size == timeSignature.totalSteps) {
      "Bar $barIndex with ${timeSignature.label} must have ${timeSignature.totalSteps} steps"
    }
  }

  fun toggleStep(stepIndex: Int, voice: DrumVoice): BarPattern {
    if (stepIndex !in steps.indices) return this
    val updated = steps.toMutableList()
    val current = updated[stepIndex]
    updated[stepIndex] = if (voice in current) current - voice else current + voice
    return copy(steps = updated)
  }

  companion object {
    const val MIN_BARS = 1
    const val MAX_BARS = 4
    const val BARS_PER_SEQUENCE = MAX_BARS
  }
}

data class RhythmSequence(
  val id: Long,
  val bars: List<BarPattern>,
  val style: GrooveStyle,
  val complexity: ComplexityLevel = ComplexityLevel.MODERATE,
) {
  init {
    require(bars.size in BarPattern.MIN_BARS..BarPattern.MAX_BARS) {
      "A rhythm sequence must have between ${BarPattern.MIN_BARS} and ${BarPattern.MAX_BARS} bars"
    }
  }

  fun toggleStep(barIndex: Int, stepIndex: Int, voice: DrumVoice): RhythmSequence {
    if (barIndex !in bars.indices) return this
    val updatedBars = bars.toMutableList()
    updatedBars[barIndex] = updatedBars[barIndex].toggleStep(stepIndex, voice)
    return copy(bars = updatedBars)
  }

  fun replaceBar(barIndex: Int, newBar: BarPattern): RhythmSequence {
    if (barIndex !in bars.indices) return this
    val updatedBars = bars.toMutableList()
    updatedBars[barIndex] = newBar.copy(barIndex = barIndex)
    return copy(bars = updatedBars)
  }

  fun removeBarAt(barIndex: Int): RhythmSequence {
    if (bars.size <= BarPattern.MIN_BARS || barIndex !in bars.indices) return this
    val reindexed =
      bars.filterIndexed { index, _ -> index != barIndex }
        .mapIndexed { newIndex, bar -> bar.copy(barIndex = newIndex) }
    return copy(bars = reindexed)
  }

  fun addBar(newBar: BarPattern): RhythmSequence {
    if (bars.size >= BarPattern.MAX_BARS) return this
    val updated = bars + newBar.copy(barIndex = bars.size)
    return copy(bars = updated)
  }
}

data class PlaybackPosition(
  val barIndex: Int = 0,
  val stepIndex: Int = 0,
  val beatIndex: Int = 0,
  val cycleCount: Int = 1,
)
