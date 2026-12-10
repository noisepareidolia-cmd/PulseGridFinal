package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.NoteName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "guitar_modes_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_MODES = stringSetPreferencesKey("favorite_modes")
        val MASTERED_MODES = stringSetPreferencesKey("mastered_modes")
        val SELECTED_ROOT = intPreferencesKey("selected_root_pitch")
        val SELECTED_BPM = intPreferencesKey("selected_bpm")
        val QUIZ_HIGH_SCORE = intPreferencesKey("quiz_high_score")
        val PRACTICE_SESSIONS = intPreferencesKey("practice_sessions")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val favoriteModes: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_MODES] ?: emptySet()
    }

    val masteredModes: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.MASTERED_MODES] ?: emptySet()
    }

    val selectedRoot: Flow<NoteName> = context.dataStore.data.map { prefs ->
        val pitch = prefs[Keys.SELECTED_ROOT] ?: NoteName.A.pitchClass
        NoteName.fromPitchClass(pitch)
    }

    val selectedBpm: Flow<Int> = context.dataStore.data.map { prefs ->
        (prefs[Keys.SELECTED_BPM] ?: 85).coerceIn(40, 200)
    }

    val quizHighScore: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.QUIZ_HIGH_SCORE] ?: 0
    }

    val practiceSessions: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.PRACTICE_SESSIONS] ?: 0
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
    }

    suspend fun toggleFavorite(modeId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_MODES] ?: emptySet()
            prefs[Keys.FAVORITE_MODES] = if (modeId in current) current - modeId else current + modeId
        }
    }

    suspend fun toggleMastered(modeId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_MODES] ?: emptySet()
            prefs[Keys.MASTERED_MODES] = if (modeId in current) current - modeId else current + modeId
        }
    }

    suspend fun setSelectedRoot(root: NoteName) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_ROOT] = root.pitchClass
        }
    }

    suspend fun setSelectedBpm(bpm: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_BPM] = bpm.coerceIn(40, 200)
        }
    }

    suspend fun recordQuizScore(score: Int) {
        context.dataStore.edit { prefs ->
            val best = prefs[Keys.QUIZ_HIGH_SCORE] ?: 0
            if (score > best) {
                prefs[Keys.QUIZ_HIGH_SCORE] = score
            }
        }
    }

    suspend fun incrementPracticeSession() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PRACTICE_SESSIONS] ?: 0
            prefs[Keys.PRACTICE_SESSIONS] = current + 1
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }
}
