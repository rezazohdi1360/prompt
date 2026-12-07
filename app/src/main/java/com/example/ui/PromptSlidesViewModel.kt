package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.LeitnerCardEntity
import com.example.data.model.LeitnerOption
import com.example.data.model.PromptSlide
import com.example.data.model.SlidePhase
import com.example.data.model.SlideTimerSettings
import com.example.data.model.StudyMode
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.PromptRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LeitnerStats(
  val totalPrompts: Int = 0,
  val removedCount: Int = 0,
  val dueNowCount: Int = 0,
  val activeReviewedCount: Int = 0,
  val boxCounts: Map<Int, Int> = emptyMap(),
)

data class PromptUiState(
  val isLoading: Boolean = true,
  val studyMode: StudyMode = StudyMode.SLIDESHOW,
  val currentSlide: PromptSlide? = null,
  val currentCardEntity: LeitnerCardEntity? = null,
  val currentPositionInDeck: Int = 0,
  val activeDeckSize: Int = 0,
  val slidePhase: SlidePhase = SlidePhase.ENGLISH,
  val phaseRemainingSec: Int = 10,
  val phaseTotalSec: Int = 10,
  val isSlideshowPaused: Boolean = false,
  val isReviewTranslationVisible: Boolean = true,
  val settings: SlideTimerSettings = SlideTimerSettings(),
  val categories: List<Pair<String, String>> = emptyList(),
  val stats: LeitnerStats = LeitnerStats(),
  val removedPrompts: List<PromptSlide> = emptyList(),
)

class PromptSlidesViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: PromptRepository

  private val _uiState = MutableStateFlow(PromptUiState())
  val uiState: StateFlow<PromptUiState> = _uiState.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private var allPrompts: List<PromptSlide> = emptyList()
  private var activeDeck: List<PromptSlide> = emptyList()
  private var currentDeckIndex: Int = 0
  private var latestCardsMap: Map<Int, LeitnerCardEntity> = emptyMap()
  private var latestSettings: SlideTimerSettings = SlideTimerSettings()
  private var timerJob: Job? = null
  private var initializedIndexFromSettings = false

  init {
    val db = AppDatabase.getInstance(application)
    val prefs = SettingsDataStore(application)
    repository = PromptRepository(application, db.leitnerDao(), prefs)

    viewModelScope.launch {
      allPrompts = repository.loadPrompts()
      val categories =
        allPrompts
          .distinctBy { it.categoryEn }
          .map { it.categoryEn to it.categoryFa }

      _uiState.update { it.copy(categories = categories) }

      combine(repository.leitnerCardsFlow, repository.settingsFlow) { cards, settings ->
          cards to settings
        }
        .collect { (cards, settings) ->
          latestCardsMap = cards.associateBy { it.promptId }
          val previousCategory = latestSettings.selectedCategoryEn
          latestSettings = settings
          rebuildDeck(
            preservePromptId =
              if (!initializedIndexFromSettings) {
                initializedIndexFromSettings = true
                settings.lastPromptId
              } else if (previousCategory != settings.selectedCategoryEn) {
                null
              } else {
                _uiState.value.currentSlide?.id
              }
          )
        }
    }
  }

  private fun rebuildDeck(preservePromptId: Int?) {
    val now = System.currentTimeMillis()
    val categoryFiltered =
      if (latestSettings.selectedCategoryEn == SlideTimerSettings.ALL_CATEGORIES) {
        allPrompts
      } else {
        allPrompts.filter { it.categoryEn == latestSettings.selectedCategoryEn }
      }

    val removedIds = latestCardsMap.values.filter { it.isRemoved }.map { it.promptId }.toSet()
    val removedPrompts = allPrompts.filter { it.id in removedIds }

    val availablePrompts = categoryFiltered.filter { it.id !in removedIds }

    activeDeck =
      if (_uiState.value.studyMode == StudyMode.REVIEW) {
        // Prioritize due cards first, then unseen cards, then future cards
        val due =
          availablePrompts.filter { slide ->
            val card = latestCardsMap[slide.id]
            card != null && card.nextReviewAtMillis <= now
          }
        val unseen = availablePrompts.filter { latestCardsMap[it.id] == null }
        val scheduledLater =
          availablePrompts
            .filter { slide ->
              val card = latestCardsMap[slide.id]
              card != null && card.nextReviewAtMillis > now
            }
            .sortedBy { latestCardsMap[it.id]?.nextReviewAtMillis ?: Long.MAX_VALUE }
        due + unseen + scheduledLater
      } else {
        availablePrompts
      }

    currentDeckIndex =
      if (activeDeck.isEmpty()) {
        0
      } else if (preservePromptId != null) {
        val foundIdx = activeDeck.indexOfFirst { it.id == preservePromptId }
        if (foundIdx >= 0) foundIdx else currentDeckIndex.coerceIn(0, activeDeck.lastIndex)
      } else {
        0
      }

    val boxCounts =
      LeitnerOption.entries.associate { option ->
        option.boxLevel to latestCardsMap.values.count { it.boxLevel == option.boxLevel }
      }
    val dueNowCount =
      allPrompts.count { slide ->
        val card = latestCardsMap[slide.id]
        card != null && !card.isRemoved && card.nextReviewAtMillis <= now
      }
    val activeReviewedCount = latestCardsMap.values.count { !it.isRemoved && it.reviewCount > 0 }

    val current = activeDeck.getOrNull(currentDeckIndex)
    _uiState.update { state ->
      state.copy(
        isLoading = false,
        currentSlide = current,
        currentCardEntity = current?.let { latestCardsMap[it.id] },
        currentPositionInDeck = if (activeDeck.isEmpty()) 0 else currentDeckIndex + 1,
        activeDeckSize = activeDeck.size,
        settings = latestSettings,
        removedPrompts = removedPrompts,
        stats =
          LeitnerStats(
            totalPrompts = allPrompts.size,
            removedCount = removedIds.size,
            dueNowCount = dueNowCount,
            activeReviewedCount = activeReviewedCount,
            boxCounts = boxCounts,
          ),
      )
    }

    if (_uiState.value.studyMode == StudyMode.SLIDESHOW && timerJob == null && activeDeck.isNotEmpty()) {
      startSlidePhase(SlidePhase.ENGLISH)
    }
  }

  fun setStudyMode(mode: StudyMode) {
    if (_uiState.value.studyMode == mode) return
    val currentId = _uiState.value.currentSlide?.id
    _uiState.update {
      it.copy(
        studyMode = mode,
        isSlideshowPaused = false,
        isReviewTranslationVisible = true,
      )
    }
    if (mode == StudyMode.SLIDESHOW) {
      rebuildDeck(preservePromptId = currentId)
      startSlidePhase(SlidePhase.ENGLISH)
    } else {
      timerJob?.cancel()
      timerJob = null
      rebuildDeck(preservePromptId = currentId)
    }
  }

  fun togglePlayPause() {
    val newPaused = !_uiState.value.isSlideshowPaused
    _uiState.update { it.copy(isSlideshowPaused = newPaused) }
    if (!newPaused && _uiState.value.studyMode == StudyMode.SLIDESHOW) {
      resumeOrTickTimer()
    } else {
      timerJob?.cancel()
      timerJob = null
    }
  }

  fun toggleReviewTranslationVisibility() {
    _uiState.update { it.copy(isReviewTranslationVisible = !it.isReviewTranslationVisible) }
  }

  fun revealPersianNowInSlideshow() {
    if (_uiState.value.studyMode != StudyMode.SLIDESHOW) return
    if (_uiState.value.slidePhase != SlidePhase.PERSIAN) {
      startSlidePhase(SlidePhase.PERSIAN)
    }
  }

  fun nextSlide() {
    if (activeDeck.isEmpty()) return
    currentDeckIndex = (currentDeckIndex + 1) % activeDeck.size
    updateCurrentSlide()
    if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
      startSlidePhase(SlidePhase.ENGLISH)
    }
  }

  fun previousSlide() {
    if (activeDeck.isEmpty()) return
    currentDeckIndex = if (currentDeckIndex - 1 < 0) activeDeck.lastIndex else currentDeckIndex - 1
    updateCurrentSlide()
    if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
      startSlidePhase(SlidePhase.ENGLISH)
    }
  }

  fun jumpToPromptNumber(promptNumber: Int) {
    val targetIdx = activeDeck.indexOfFirst { it.id == promptNumber }
    if (targetIdx >= 0) {
      currentDeckIndex = targetIdx
      updateCurrentSlide()
      if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
        startSlidePhase(SlidePhase.ENGLISH)
      }
      _snackbarEvents.tryEmit("رفتن به پرامپت شماره $promptNumber")
    } else {
      _snackbarEvents.tryEmit("پرامپت شماره $promptNumber در فهرست فعال یافت نشد")
    }
  }

  fun onLeitnerSelect(option: LeitnerOption) {
    val slide = _uiState.value.currentSlide ?: return
    val now = System.currentTimeMillis()
    viewModelScope.launch {
      // Advance index before or after Flow update
      val nextIdAfterChoice =
        if (activeDeck.size > 1) {
          activeDeck[(currentDeckIndex + 1) % activeDeck.size].id
        } else {
          null
        }
      repository.recordLeitnerChoice(slide.id, option, now)
      val msg =
        if (option.removesCard) {
          "جمله #${slide.id} در جعبه ۳۰ روز تمام شد و از مرور حذف گردید"
        } else {
          "جمله #${slide.id}: ${option.labelFa} (${option.intervalLabelFa})"
        }
      _snackbarEvents.tryEmit(msg)

      if (nextIdAfterChoice != null && !option.removesCard) {
        val nextIdx = activeDeck.indexOfFirst { it.id == nextIdAfterChoice }
        if (nextIdx >= 0) {
          currentDeckIndex = nextIdx
          updateCurrentSlide()
        }
      }
    }
  }

  fun restoreRemovedPrompt(promptId: Int) {
    viewModelScope.launch {
      repository.restorePrompt(promptId)
      _snackbarEvents.tryEmit("جمله #$promptId به چرخه مرور بازگردانده شد")
    }
  }

  fun resetAllLeitner() {
    viewModelScope.launch {
      repository.resetAllLeitner()
      _snackbarEvents.tryEmit("تمام پیشرفت جعبه لایتنر بازنشانی شد")
    }
  }

  fun updateTimers(englishSec: Int, gapSec: Int, persianSec: Int) {
    viewModelScope.launch {
      repository.updateTimers(englishSec, gapSec, persianSec)
      _snackbarEvents.tryEmit("زمان‌بندی اسلایدها ذخیره شد")
      if (_uiState.value.studyMode == StudyMode.SLIDESHOW) {
        startSlidePhase(SlidePhase.ENGLISH)
      }
    }
  }

  fun updateCategory(categoryEn: String) {
    viewModelScope.launch {
      repository.updateCategory(categoryEn)
    }
  }

  private fun updateCurrentSlide() {
    val current = activeDeck.getOrNull(currentDeckIndex)
    _uiState.update {
      it.copy(
        currentSlide = current,
        currentCardEntity = current?.let { slide -> latestCardsMap[slide.id] },
        currentPositionInDeck = if (activeDeck.isEmpty()) 0 else currentDeckIndex + 1,
        activeDeckSize = activeDeck.size,
      )
    }
    if (current != null) {
      viewModelScope.launch { repository.updateLastPromptId(current.id) }
    }
  }

  private fun startSlidePhase(phase: SlidePhase) {
    val totalSec =
      when (phase) {
        SlidePhase.ENGLISH -> latestSettings.englishDurationSec
        SlidePhase.GAP -> latestSettings.gapDurationSec
        SlidePhase.PERSIAN -> latestSettings.persianDurationSec
      }
    _uiState.update {
      it.copy(
        slidePhase = phase,
        phaseRemainingSec = totalSec,
        phaseTotalSec = totalSec,
      )
    }
    if (!_uiState.value.isSlideshowPaused) {
      resumeOrTickTimer()
    }
  }

  private fun resumeOrTickTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val state = _uiState.value
          if (state.studyMode != StudyMode.SLIDESHOW || state.isSlideshowPaused || activeDeck.isEmpty()) {
            break
          }
          val nextRemaining = state.phaseRemainingSec - 1
          if (nextRemaining > 0) {
            _uiState.update { it.copy(phaseRemainingSec = nextRemaining) }
          } else {
            when (state.slidePhase) {
              SlidePhase.ENGLISH -> startSlidePhase(SlidePhase.GAP)
              SlidePhase.GAP -> startSlidePhase(SlidePhase.PERSIAN)
              SlidePhase.PERSIAN -> {
                currentDeckIndex = (currentDeckIndex + 1) % activeDeck.size
                updateCurrentSlide()
                startSlidePhase(SlidePhase.ENGLISH)
              }
            }
            break
          }
        }
      }
  }

  override fun onCleared() {
    timerJob?.cancel()
    super.onCleared()
  }
}
