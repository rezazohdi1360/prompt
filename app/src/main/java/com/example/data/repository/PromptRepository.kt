package com.example.data.repository

import android.content.Context
import com.example.data.local.LeitnerCardEntity
import com.example.data.local.LeitnerDao
import com.example.data.model.LeitnerOption
import com.example.data.model.PromptSlide
import com.example.data.model.SlideTimerSettings
import com.example.data.parser.PromptParser
import com.example.data.preferences.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PromptRepository(
  private val context: Context,
  private val leitnerDao: LeitnerDao,
  private val settingsDataStore: SettingsDataStore,
) {
  @Volatile private var cachedSlides: List<PromptSlide>? = null

  val leitnerCardsFlow: Flow<List<LeitnerCardEntity>> = leitnerDao.observeAllCards()
  val settingsFlow: Flow<SlideTimerSettings> = settingsDataStore.settingsFlow

  suspend fun loadPrompts(): List<PromptSlide> {
    cachedSlides?.let { return it }
    return withContext(Dispatchers.IO) {
      context.assets.open("prompts_3000.txt").use { stream ->
        PromptParser.parse(stream).also { cachedSlides = it }
      }
    }
  }

  suspend fun recordLeitnerChoice(promptId: Int, option: LeitnerOption, nowMillis: Long) {
    val existing = leitnerDao.getCard(promptId)
    val updated =
      LeitnerCardEntity(
        promptId = promptId,
        boxLevel = option.boxLevel,
        nextReviewAtMillis = nowMillis + option.intervalMillis,
        lastReviewedAtMillis = nowMillis,
        reviewCount = (existing?.reviewCount ?: 0) + 1,
        isRemoved = option.removesCard,
      )
    leitnerDao.upsertCard(updated)
  }

  suspend fun restorePrompt(promptId: Int) {
    leitnerDao.restoreCard(promptId)
  }

  suspend fun resetAllLeitner() {
    leitnerDao.clearAll()
  }

  suspend fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    settingsDataStore.updateTimers(englishSec, gapSec, persianSec)
  }

  suspend fun updateCategory(categoryEn: String) {
    settingsDataStore.updateCategory(categoryEn)
  }

  suspend fun updateLastPromptId(promptId: Int) {
    settingsDataStore.updateLastPromptId(promptId)
  }
}
