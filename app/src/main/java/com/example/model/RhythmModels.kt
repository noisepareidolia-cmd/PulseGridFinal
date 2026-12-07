package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class AppLanguage(
  val code: String,
  val shortLabel: String,
  val localeTag: String,
) {
  UKRAINIAN("uk", "UA", "uk"),
  ENGLISH("en", "EN", "en");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: UKRAINIAN
  }
}

enum class DrumVoice {
  KICK,
  SNARE,
  HI_HAT,
  CRASH,
}

enum class BarSubdivision(
  val shortLabel: String,
  val displayName: String,
  val englishName: String,
  @param:StringRes val labelRes: Int,
) {
  STRAIGHT("16", "Рівна (16)", "Straight (16)", R.string.subdivision_straight),
  DUPLET("2", "Дуоль (2)", "Duplet (2)", R.string.subdivision_duplet),
  TRIPLET("3", "Тріолі (3)", "Triplets (3)", R.string.subdivision_triplet),
  QUADRUPLET("4", "Квартоль (4)", "Quadruplet (4)", R.string.subdivision_quadruplet),
  QUINTUPLET("5", "Квінтоль (5)", "Quintuplet (5)", R.string.subdivision_quintuplet),
  SEXTUPLET("6", "Секстолі (6)", "Sextuplets (6)", R.string.subdivision_sextuplet),
  SEPTUPLET("7", "Септоль (7)", "Septuplet (7)", R.string.subdivision_septuplet),
  OCTUPLET("8", "Октоль (8)", "Octuplet (8)", R.string.subdivision_octuplet);

  fun label(language: AppLanguage): String =
    if (language == AppLanguage.UKRAINIAN) displayName else englishName
}

enum class SubdivisionPreference(
  val displayName: String,
  val englishName: String,
  @param:StringRes val labelRes: Int,
) {
  STRAIGHT("Рівна", "Straight", R.string.sub_pref_straight),
  DUPLET("Дуоль", "Duplet", R.string.sub_pref_duplet),
  TRIPLET("Тріолі", "Triplets", R.string.sub_pref_triplet),
  QUADRUPLET("Квартоль", "Quadruplet", R.string.sub_pref_quadruplet),
  QUINTUPLET("Квінтоль", "Quintuplet", R.string.sub_pref_quintuplet),
  SEXTUPLET("Секстолі", "Sextuplets", R.string.sub_pref_sextuplet),
  SEPTUPLET("Септоль", "Septuplet", R.string.sub_pref_septuplet),
  OCTUPLET("Октоль", "Octuplet", R.string.sub_pref_octuplet),
  MIXED("Авто", "Auto", R.string.sub_pref_mixed);

  fun label(language: AppLanguage): String =
    if (language == AppLanguage.UKRAINIAN) displayName else englishName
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

  val isEighthMeter: Boolean
    get() = stepsPerBeat == 2

  val totalSteps: Int
    get() = beats * stepsPerBeat

  fun stepsPerBeatFor(subdivision: BarSubdivision): Int =
    if (isEighthMeter) {
      when (subdivision) {
        BarSubdivision.STRAIGHT, BarSubdivision.DUPLET -> 2
        BarSubdivision.TRIPLET, BarSubdivision.SEXTUPLET -> 3
        BarSubdivision.QUADRUPLET -> 4
        BarSubdivision.QUINTUPLET -> 5
        BarSubdivision.SEPTUPLET -> 7
        BarSubdivision.OCTUPLET -> 8
      }
    } else {
      when (subdivision) {
        BarSubdivision.STRAIGHT, BarSubdivision.QUADRUPLET -> 4
        BarSubdivision.DUPLET -> 2
        BarSubdivision.TRIPLET -> 3
        BarSubdivision.QUINTUPLET -> 5
        BarSubdivision.SEXTUPLET -> 6
        BarSubdivision.SEPTUPLET -> 7
        BarSubdivision.OCTUPLET -> 8
      }
    }

  fun stepsPerQuarterFor(subdivision: BarSubdivision): Double {
    val spb = stepsPerBeatFor(subdivision).toDouble()
    return if (isEighthMeter) spb * 2.0 else spb
  }

  fun totalStepsFor(subdivision: BarSubdivision): Int =
    beats * stepsPerBeatFor(subdivision)

  fun clickStepIntervalFor(subdivision: BarSubdivision): Int {
    val beatsPerClick = (clickStepInterval / stepsPerBeat).coerceAtLeast(1)
    return beatsPerClick * stepsPerBeatFor(subdivision)
  }
}

enum class GrooveStyle(
  val displayName: String,
  val englishName: String,
  @param:StringRes val labelRes: Int,
) {
  HIP_HOP("Хіп-хоп", "Hip-Hop", R.string.style_hip_hop),
  JAZZ("Джаз", "Jazz", R.string.style_jazz),
  BLUES("Блюз", "Blues", R.string.style_blues),
  PUNK_ROCK("Панк-рок", "Punk Rock", R.string.style_punk_rock),
  METAL("Метал", "Metal", R.string.style_metal),
  PROGRESSIVE("Прогресив", "Progressive", R.string.style_progressive),
  MATH_ROCK("Математика", "Math Rock", R.string.style_math_rock),
  POLYRHYTHM("Поліритмія", "Polyrhythm", R.string.style_polyrhythm),
  AUTO_MIX("Авто-мікс", "Auto-Mix", R.string.style_auto_mix);

  fun label(language: AppLanguage): String =
    if (language == AppLanguage.UKRAINIAN) displayName else englishName
}

enum class ComplexityLevel(
  val displayName: String,
  val englishName: String,
  @param:StringRes val labelRes: Int,
  val kickScale: Float,
  val snareScale: Float,
  val hatScale: Float,
  val syncopationBoost: Float,
) {
  SIMPLE("Простий", "Simple", R.string.complexity_simple, kickScale = 0.72f, snareScale = 0.74f, hatScale = 0.74f, syncopationBoost = 0f),
  MODERATE("Середній", "Medium", R.string.complexity_moderate, kickScale = 1.0f, snareScale = 1.0f, hatScale = 1.0f, syncopationBoost = 0.12f),
  COMPLEX("Складний", "Complex", R.string.complexity_complex, kickScale = 1.28f, snareScale = 1.30f, hatScale = 1.34f, syncopationBoost = 0.30f),
  RANDOM("Авто", "Auto", R.string.complexity_random, kickScale = 1.0f, snareScale = 1.0f, hatScale = 1.0f, syncopationBoost = 0.14f);

  fun label(language: AppLanguage): String =
    if (language == AppLanguage.UKRAINIAN) displayName else englishName
}

data class BarPattern(
  val barIndex: Int,
  val timeSignature: TimeSignature = TimeSignature.FOUR_FOUR,
  val subdivision: BarSubdivision = BarSubdivision.STRAIGHT,
  val steps: List<Set<DrumVoice>>,
  val style: GrooveStyle = GrooveStyle.HIP_HOP,
  val complexity: ComplexityLevel = ComplexityLevel.MODERATE,
) {
  init {
    require(barIndex in 0 until MAX_BARS) { "barIndex must be 0..${MAX_BARS - 1}" }
    val expectedSteps = timeSignature.totalStepsFor(subdivision)
    require(steps.size == expectedSteps) {
      "Bar $barIndex with ${timeSignature.label} (${subdivision.shortLabel}) must have $expectedSteps steps"
    }
  }

  val stepsPerBeat: Int
    get() = timeSignature.stepsPerBeatFor(subdivision)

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
