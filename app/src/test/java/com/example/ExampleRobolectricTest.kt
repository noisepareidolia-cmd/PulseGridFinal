package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.ComplexityLevel
import com.example.model.DrumVoice
import com.example.model.GrooveStyle
import com.example.model.SubdivisionPreference
import com.example.rhythm.RhythmGenerator
import com.example.ui.PulseGridScreen
import com.example.ui.PulseGridUiState
import com.example.ui.RhythmViewModel
import com.example.ui.theme.PulseGridTheme
import java.util.Locale
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read ukrainian and english strings from localized contexts`() {
    val base = ApplicationProvider.getApplicationContext<Context>()

    val ukConfig = Configuration(base.resources.configuration).apply {
      setLocales(LocaleList(Locale.forLanguageTag("uk")))
    }
    val ukContext = base.createConfigurationContext(ukConfig)
    assertEquals("PulseGrid", ukContext.getString(R.string.app_name))
    assertEquals("Грати", ukContext.getString(R.string.action_play))
    assertEquals("Новий ритм", ukContext.getString(R.string.action_new_pattern))
    assertEquals("Кік", ukContext.getString(R.string.voice_kick))
    assertEquals("Снейр", ukContext.getString(R.string.voice_snare))
    assertEquals("Хет", ukContext.getString(R.string.voice_hat))
    assertEquals("Рівна", ukContext.getString(R.string.sub_pref_straight))
    assertEquals("Тріолі", ukContext.getString(R.string.sub_pref_triplet))
    assertEquals("Секстолі", ukContext.getString(R.string.sub_pref_sextuplet))
    assertEquals("Рівна (16)", ukContext.getString(R.string.subdivision_straight))
    assertEquals("Тріолі (3)", ukContext.getString(R.string.subdivision_triplet))
    assertEquals("Секстолі (6)", ukContext.getString(R.string.subdivision_sextuplet))

    val enConfig = Configuration(base.resources.configuration).apply {
      setLocales(LocaleList(Locale.forLanguageTag("en")))
    }
    val enContext = base.createConfigurationContext(enConfig)
    assertEquals("PulseGrid", enContext.getString(R.string.app_name))
    assertEquals("Play", enContext.getString(R.string.action_play))
    assertEquals("New Pattern", enContext.getString(R.string.action_new_pattern))
    assertEquals("Kick", enContext.getString(R.string.voice_kick))
    assertEquals("Snare", enContext.getString(R.string.voice_snare))
    assertEquals("Hi-Hat", enContext.getString(R.string.voice_hat))
    assertEquals("Straight", enContext.getString(R.string.sub_pref_straight))
    assertEquals("Triplets", enContext.getString(R.string.sub_pref_triplet))
    assertEquals("Sextuplets", enContext.getString(R.string.sub_pref_sextuplet))
  }

  @Test
  fun `spoilers start collapsed, language toggles, and all four bars render`() {
    val gen = RhythmGenerator(Random(11))
    val current = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.RANDOM, 1L)
    val next = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.RANDOM, 2L)
    val state = PulseGridUiState(currentSequence = current, nextSequence = next)

    var selectedLanguage = state.language
    var randomizedBarIndex = -1
    var randomAllClicked = false

    composeTestRule.setContent {
      PulseGridTheme {
        PulseGridScreen(
          uiState = state,
          onTogglePlayPause = {},
          onRandomizeAll = { randomAllClicked = true },
          onRerollUpcoming = {},
          onAdjustBpm = {},
          onSetBpm = {},
          onTapTempo = {},
          onSelectLanguage = { selectedLanguage = it },
          onToggleContinuous = {},
          onSetBarTimeSignature = { _, _ -> },
          onSetBarSubdivision = { _, _ -> },
          onSetBarStyle = { _, _ -> },
          onSetBarComplexity = { _, _ -> },
          onRandomizeBar = { randomizedBarIndex = it },
          onToggleBarLoop = {},
          onClearBarLoop = {},
          onRemoveBar = {},
          onAddBar = {},
          onToggleMuteVoice = {},
          onSetVoiceVolume = { _, _ -> },
          onToggleClick = {},
          onToggleStep = { _, _, _ -> },
        )
      }
    }

    composeTestRule.onNodeWithTag("mixed_meters_toggle_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("subdivision_spoiler_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_volume_slider").assertDoesNotExist()
    composeTestRule.onNodeWithTag("swing_toggle_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("random_all_button").assertIsDisplayed().performClick()
    assertTrue(randomAllClicked)
    composeTestRule.onNodeWithTag("randomize_bar_button_2").performScrollTo().performClick()
    assertEquals(1, randomizedBarIndex)

    composeTestRule.onNodeWithTag("language_toggle_button").assertIsDisplayed().performClick()
    assertEquals(AppLanguage.ENGLISH, selectedLanguage)

    composeTestRule.onNodeWithTag("style_spoiler_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("complexity_spoiler_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("style_chip_polyrhythm").assertDoesNotExist()
    composeTestRule.onNodeWithTag("complexity_chip_complex").assertDoesNotExist()

    composeTestRule.onNodeWithTag("bar_card_1").assertExists()
    composeTestRule.onNodeWithTag("bar_style_button_1").assertExists()
    composeTestRule.onNodeWithTag("bar_complexity_button_1").assertExists()
    composeTestRule.onNodeWithTag("bar_card_2").assertExists()
    composeTestRule.onNodeWithTag("bar_card_3").assertExists()
    composeTestRule.onNodeWithTag("bar_card_4").assertExists()

    assertTrue(GrooveStyle.POLYRHYTHM.displayName == "Поліритмія")
    assertTrue(GrooveStyle.BLUES.displayName == "Блюз")
  }

  @Test
  fun `kick snare and hi-hat volume knobs render and adjust individual voice levels`() {
    val gen = RhythmGenerator(Random(21))
    val current = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.MODERATE, 1L)
    val next = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.MODERATE, 2L)
    val initialVolumes =
      mapOf(
        DrumVoice.KICK to 0.8f,
        DrumVoice.SNARE to 0.5f,
        DrumVoice.HI_HAT to 0.35f,
        DrumVoice.CRASH to 0.6f,
      )
    val updatedCalls = mutableListOf<Pair<DrumVoice, Float>>()

    composeTestRule.setContent {
      PulseGridTheme {
        PulseGridScreen(
          uiState =
            PulseGridUiState(
              currentSequence = current,
              nextSequence = next,
              voiceVolumes = initialVolumes,
            ),
          onTogglePlayPause = {},
          onRandomizeAll = {},
          onRerollUpcoming = {},
          onAdjustBpm = {},
          onSetBpm = {},
          onTapTempo = {},
          onSelectLanguage = {},
          onToggleContinuous = {},
          onSetBarTimeSignature = { _, _ -> },
          onSetBarSubdivision = { _, _ -> },
          onSetBarStyle = { _, _ -> },
          onSetBarComplexity = { _, _ -> },
          onRandomizeBar = {},
          onToggleBarLoop = {},
          onClearBarLoop = {},
          onRemoveBar = {},
          onAddBar = {},
          onToggleMuteVoice = {},
          onSetVoiceVolume = { voice, vol -> updatedCalls += voice to vol },
          onToggleClick = {},
          onToggleStep = { _, _, _ -> },
        )
      }
    }

    composeTestRule.onNodeWithTag("mute_voice_crash").assertIsDisplayed()
    composeTestRule.onNodeWithTag("volume_knob_kick").assertIsDisplayed()
    composeTestRule.onNodeWithTag("volume_knob_snare").assertIsDisplayed()
    composeTestRule.onNodeWithTag("volume_knob_hi_hat").assertIsDisplayed()
    composeTestRule.onNodeWithTag("volume_knob_crash").assertIsDisplayed()

    composeTestRule.onNodeWithTag("volume_value_kick").assertTextEquals("80%")
    composeTestRule.onNodeWithTag("volume_value_snare").assertTextEquals("50%")
    composeTestRule.onNodeWithTag("volume_value_hi_hat").assertTextEquals("35%")
    composeTestRule.onNodeWithTag("volume_value_crash").assertTextEquals("60%")

    composeTestRule.onNodeWithTag("volume_knob_kick").performSemanticsAction(SemanticsActions.SetProgress) {
      it(0.65f)
    }
    composeTestRule.onNodeWithTag("volume_knob_snare").performSemanticsAction(SemanticsActions.SetProgress) {
      it(0.90f)
    }
    composeTestRule.onNodeWithTag("volume_knob_hi_hat").performSemanticsAction(SemanticsActions.SetProgress) {
      it(0.20f)
    }
    composeTestRule.onNodeWithTag("volume_knob_crash").performSemanticsAction(SemanticsActions.SetProgress) {
      it(0.75f)
    }

    assertEquals(
      listOf(
        DrumVoice.KICK to 0.65f,
        DrumVoice.SNARE to 0.90f,
        DrumVoice.HI_HAT to 0.20f,
        DrumVoice.CRASH to 0.75f,
      ),
      updatedCalls,
    )

    val viewModel = RhythmViewModel()
    viewModel.setVoiceVolume(DrumVoice.KICK, 0.42f)
    viewModel.setVoiceVolume(DrumVoice.SNARE, 1.4f)
    viewModel.setVoiceVolume(DrumVoice.HI_HAT, -0.3f)
    viewModel.setVoiceVolume(DrumVoice.CRASH, 0.55f)
    val vmVolumes = viewModel.uiState.value.voiceVolumes
    assertEquals(0.42f, vmVolumes[DrumVoice.KICK] ?: -1f, 0.0001f)
    assertEquals(1.0f, vmVolumes[DrumVoice.SNARE] ?: -1f, 0.0001f)
    assertEquals(0.0f, vmVolumes[DrumVoice.HI_HAT] ?: -1f, 0.0001f)
    assertEquals(0.55f, vmVolumes[DrumVoice.CRASH] ?: -1f, 0.0001f)
  }
}
