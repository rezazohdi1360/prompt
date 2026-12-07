package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SlideTimerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "slide_settings")

class SettingsDataStore(private val context: Context) {
  private object Keys {
    val ENGLISH_DURATION_SEC = intPreferencesKey("english_duration_sec")
    val GAP_DURATION_SEC = intPreferencesKey("gap_duration_sec")
    val PERSIAN_DURATION_SEC = intPreferencesKey("persian_duration_sec")
    val SELECTED_CATEGORY_EN = stringPreferencesKey("selected_category_en")
    val LAST_PROMPT_ID = intPreferencesKey("last_prompt_id")
  }

  val settingsFlow: Flow<SlideTimerSettings> =
    context.dataStore.data.map { prefs ->
      SlideTimerSettings(
        englishDurationSec =
          (prefs[Keys.ENGLISH_DURATION_SEC] ?: 10).coerceIn(
            SlideTimerSettings.MIN_SENTENCE_SEC,
            SlideTimerSettings.MAX_SENTENCE_SEC,
          ),
        gapDurationSec =
          (prefs[Keys.GAP_DURATION_SEC] ?: 5).coerceIn(
            SlideTimerSettings.MIN_GAP_SEC,
            SlideTimerSettings.MAX_GAP_SEC,
          ),
        persianDurationSec =
          (prefs[Keys.PERSIAN_DURATION_SEC] ?: 10).coerceIn(
            SlideTimerSettings.MIN_SENTENCE_SEC,
            SlideTimerSettings.MAX_SENTENCE_SEC,
          ),
        selectedCategoryEn =
          prefs[Keys.SELECTED_CATEGORY_EN] ?: SlideTimerSettings.ALL_CATEGORIES,
        lastPromptId = prefs[Keys.LAST_PROMPT_ID] ?: 1,
      )
    }

  suspend fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ENGLISH_DURATION_SEC] =
        englishSec.coerceIn(
          SlideTimerSettings.MIN_SENTENCE_SEC,
          SlideTimerSettings.MAX_SENTENCE_SEC,
        )
      prefs[Keys.GAP_DURATION_SEC] =
        gapSec.coerceIn(SlideTimerSettings.MIN_GAP_SEC, SlideTimerSettings.MAX_GAP_SEC)
      prefs[Keys.PERSIAN_DURATION_SEC] =
        persianSec.coerceIn(
          SlideTimerSettings.MIN_SENTENCE_SEC,
          SlideTimerSettings.MAX_SENTENCE_SEC,
        )
    }
  }

  suspend fun updateCategory(categoryEn: String) {
    context.dataStore.edit { prefs -> prefs[Keys.SELECTED_CATEGORY_EN] = categoryEn }
  }

  suspend fun updateLastPromptId(promptId: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_PROMPT_ID] = promptId }
  }
}
