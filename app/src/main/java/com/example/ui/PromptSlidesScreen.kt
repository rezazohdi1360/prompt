package com.example.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.SlidePhase
import com.example.data.model.StudyMode
import com.example.ui.components.EnglishPromptCard
import com.example.ui.components.LeitnerStatsBottomSheet
import com.example.ui.components.OpenBookDividerBadge
import com.example.ui.components.PersianTranslationCard
import com.example.ui.components.ReviewControlsSection
import com.example.ui.components.RoyalSlideBackdrop
import com.example.ui.components.SlideHeroEmblems
import com.example.ui.components.SlideSettingsBottomSheet
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun PromptSlidesScreen(viewModel: PromptSlidesViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var showSettingsSheet by remember { mutableStateOf(false) }
  var showStatsSheet by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  Scaffold(
    containerColor = DeepRoyalBlue,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      RoyalSlideBackdrop()

      if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularProgressIndicator(color = GoldBright)
            Text(
              text = "در حال بارگذاری ۳۰۰۰ پرامپت...",
              color = Color.White,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      } else {
        val configuration = LocalConfiguration.current
        BoxWithConstraints(
          modifier =
            Modifier
              .fillMaxSize()
              .statusBarsPadding()
              .navigationBarsPadding()
              .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
          val isLandscape =
            configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || maxWidth > maxHeight

          Column(modifier = Modifier.fillMaxSize()) {
            TopControlBar(
              studyMode = uiState.studyMode,
              isPaused = uiState.isSlideshowPaused,
              phase = uiState.slidePhase,
              remainingSec = uiState.phaseRemainingSec,
              positionInDeck = uiState.currentPositionInDeck,
              deckSize = uiState.activeDeckSize,
              compact = isLandscape,
              onSelectMode = viewModel::setStudyMode,
              onTogglePlayPause = viewModel::togglePlayPause,
              onOpenSettings = { showSettingsSheet = true },
              onOpenStats = { showStatsSheet = true },
            )

            val slide = uiState.currentSlide
            if (slide == null) {
              EmptyDeckState(
                onResetLeitner = viewModel::resetAllLeitner,
                modifier = Modifier.weight(1f).fillMaxWidth(),
              )
            } else {
              if (!isLandscape) {
                // PORTRAIT LAYOUT (Figure 01 style: Top hero emblems -> English Card -> Book Badge -> Persian Card)
                Column(
                  modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Spacer(modifier = Modifier.height(6.dp))
                  SlideHeroEmblems(categoryFa = slide.categoryFa)
                  Spacer(modifier = Modifier.height(10.dp))

                  EnglishPromptCard(
                    slide = slide,
                    cardEntity = uiState.currentCardEntity,
                    compact = false,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                  )

                  Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    OpenBookDividerBadge()
                  }

                  PersianTranslationCard(
                    slide = slide,
                    studyMode = uiState.studyMode,
                    slidePhase = uiState.slidePhase,
                    phaseRemainingSec = uiState.phaseRemainingSec,
                    phaseTotalSec = uiState.phaseTotalSec,
                    isReviewTranslationVisible = uiState.isReviewTranslationVisible,
                    onToggleReviewTranslation = viewModel::toggleReviewTranslationVisibility,
                    onRevealNowInSlideshow = viewModel::revealPersianNowInSlideshow,
                    compact = false,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                  )

                  Spacer(modifier = Modifier.height(6.dp))
                }
              } else {
                // LANDSCAPE LAYOUT (Side-by-side English Card <-> Book Badge <-> Persian Card)
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                      modifier = Modifier.fillMaxSize(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      EnglishPromptCard(
                        slide = slide,
                        cardEntity = uiState.currentCardEntity,
                        compact = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                      )

                      OpenBookDividerBadge()

                      PersianTranslationCard(
                        slide = slide,
                        studyMode = uiState.studyMode,
                        slidePhase = uiState.slidePhase,
                        phaseRemainingSec = uiState.phaseRemainingSec,
                        phaseTotalSec = uiState.phaseTotalSec,
                        isReviewTranslationVisible = uiState.isReviewTranslationVisible,
                        onToggleReviewTranslation = viewModel::toggleReviewTranslationVisibility,
                        onRevealNowInSlideshow = viewModel::revealPersianNowInSlideshow,
                        compact = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                      )
                    }
                  }
                }
              }
            }

            // Review Controls (Blue Next + Red Prev + 6 R-to-L colored Leitner buttons)
            // Completely hidden & vanished in Slideshow Mode!
            ReviewControlsSection(
              visible = uiState.studyMode == StudyMode.REVIEW && uiState.currentSlide != null,
              onNext = viewModel::nextSlide,
              onPrevious = viewModel::previousSlide,
              onSelectLeitner = viewModel::onLeitnerSelect,
              compactLandscape = isLandscape,
            )

            // Slim decorative footer in Slideshow mode
            if (uiState.studyMode == StudyMode.SLIDESHOW && !isLandscape) {
              SlideshowFooterStatus(
                phase = uiState.slidePhase,
                remainingSec = uiState.phaseRemainingSec,
                position = uiState.currentPositionInDeck,
                total = uiState.activeDeckSize,
              )
            }
          }
        }
      }
    }
  }

  if (showSettingsSheet) {
    SlideSettingsBottomSheet(
      settings = uiState.settings,
      categories = uiState.categories,
      onDismiss = { showSettingsSheet = false },
      onSaveTimers = viewModel::updateTimers,
      onSelectCategory = viewModel::updateCategory,
      onJumpToPrompt = viewModel::jumpToPromptNumber,
    )
  }

  if (showStatsSheet) {
    LeitnerStatsBottomSheet(
      stats = uiState.stats,
      removedPrompts = uiState.removedPrompts,
      onDismiss = { showStatsSheet = false },
      onRestorePrompt = viewModel::restoreRemovedPrompt,
      onResetAll = viewModel::resetAllLeitner,
    )
  }
}

@Composable
private fun TopControlBar(
  studyMode: StudyMode,
  isPaused: Boolean,
  phase: SlidePhase,
  remainingSec: Int,
  positionInDeck: Int,
  deckSize: Int,
  compact: Boolean,
  onSelectMode: (StudyMode) -> Unit,
  onTogglePlayPause: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenStats: () -> Unit,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = if (compact) 4.dp else 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Mode Switcher Pill (Slideshow vs Leitner Review)
      Row(
        modifier =
          Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(DeepRoyalBlue.copy(alpha = 0.78f))
            .border(1.dp, GoldBright.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ModePillButton(
          text = stringResource(R.string.mode_slideshow),
          selected = studyMode == StudyMode.SLIDESHOW,
          onClick = { onSelectMode(StudyMode.SLIDESHOW) },
          testTag = "mode_slideshow_button",
        )
        ModePillButton(
          text = stringResource(R.string.mode_review),
          selected = studyMode == StudyMode.REVIEW,
          onClick = { onSelectMode(StudyMode.REVIEW) },
          testTag = "mode_review_button",
        )
      }

      // Action Icons (Play/Pause in Slideshow, Stats, Settings)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        if (studyMode == StudyMode.SLIDESHOW) {
          Surface(
            color = ElectricBlue.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.padding(end = 2.dp),
          ) {
            val phaseLabel =
              when (phase) {
                SlidePhase.ENGLISH -> "EN"
                SlidePhase.GAP -> "وقفه"
                SlidePhase.PERSIAN -> "FA"
              }
            Text(
              text = "$phaseLabel ${remainingSec}s",
              color = GoldLight,
              fontFamily = VazirmatnFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          IconButton(
            onClick = onTogglePlayPause,
            modifier = Modifier.size(48.dp).testTag("play_pause_button"),
          ) {
            Icon(
              imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
              contentDescription = stringResource(R.string.cd_play_pause),
              tint = Color.White,
            )
          }
        } else {
          Text(
            text = "$positionInDeck/$deckSize",
            color = GoldLight,
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 6.dp),
          )
        }

        IconButton(
          onClick = onOpenStats,
          modifier = Modifier.size(48.dp).testTag("stats_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.BarChart,
            contentDescription = stringResource(R.string.cd_stats),
            tint = CyanGlow,
          )
        }

        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.size(48.dp).testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = GoldBright,
          )
        }
      }
    }
  }
}

@Composable
private fun ModePillButton(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    color = if (selected) ElectricBlue else Color.Transparent,
    contentColor = if (selected) Color.White else GoldLight.copy(alpha = 0.85f),
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.testTag(testTag),
  ) {
    Text(
      text = text,
      fontFamily = VazirmatnFontFamily,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      fontSize = 11.sp,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
    )
  }
}

@Composable
private fun SlideshowFooterStatus(
  phase: SlidePhase,
  remainingSec: Int,
  position: Int,
  total: Int,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    val phaseText =
      when (phase) {
        SlidePhase.ENGLISH -> stringResource(R.string.phase_english)
        SlidePhase.GAP -> stringResource(R.string.phase_gap)
        SlidePhase.PERSIAN -> stringResource(R.string.phase_persian)
      }
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$phaseText ($remainingSec ثانیه)",
        color = GoldLight,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
      )
      Text(
        text = "اسلاید $position از $total",
        color = Color.White.copy(alpha = 0.85f),
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
      )
    }
  }
}

@Composable
private fun EmptyDeckState(
  onResetLeitner: () -> Unit,
  modifier: Modifier = Modifier,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoStories,
          contentDescription = null,
          tint = GoldBright,
          modifier = Modifier.size(56.dp),
        )
        Text(
          text = "تمام جملات این دسته با موفقیت مرور و حذف شدند!",
          color = Color.White,
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          textAlign = TextAlign.Center,
        )
        Button(
          onClick = onResetLeitner,
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        ) {
          Text("بازنشانی جعبه لایتنر", fontFamily = VazirmatnFontFamily)
        }
      }
    }
  }
}
