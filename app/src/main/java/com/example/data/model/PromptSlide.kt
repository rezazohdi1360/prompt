package com.example.data.model

data class PromptSlide(
  val id: Int,
  val categoryEn: String,
  val categoryFa: String,
  val englishText: String,
  val persianText: String,
)

enum class StudyMode {
  SLIDESHOW,
  REVIEW,
}

enum class SlidePhase {
  ENGLISH,
  GAP,
  PERSIAN,
}

/**
 * Ordered from Right-to-Left as requested:
 * 1. Blue   - خیلی سخت   - ۱ دقیقه
 * 2. Red    - سخت        - ۵ دقیقه
 * 3. Yellow - نیمه سخت   - ۱ روز
 * 4. Green  - آسان       - ۳ روز
 * 5. Blue   - خیلی آسان  - ۱ هفته
 * 6. Orange - تمام       - ۳۰ روز (حذف از مرور فعال)
 */
enum class LeitnerOption(
  val boxLevel: Int,
  val labelFa: String,
  val intervalLabelFa: String,
  val intervalMillis: Long,
  val removesCard: Boolean,
) {
  VERY_HARD(
    boxLevel = 1,
    labelFa = "خیلی سخت",
    intervalLabelFa = "۱ دقیقه",
    intervalMillis = 60_000L,
    removesCard = false,
  ),
  HARD(
    boxLevel = 2,
    labelFa = "سخت",
    intervalLabelFa = "۵ دقیقه",
    intervalMillis = 5 * 60_000L,
    removesCard = false,
  ),
  MEDIUM(
    boxLevel = 3,
    labelFa = "نیمه سخت",
    intervalLabelFa = "۱ روز",
    intervalMillis = 24 * 60 * 60_000L,
    removesCard = false,
  ),
  EASY(
    boxLevel = 4,
    labelFa = "آسان",
    intervalLabelFa = "۳ روز",
    intervalMillis = 3 * 24 * 60 * 60_000L,
    removesCard = false,
  ),
  VERY_EASY(
    boxLevel = 5,
    labelFa = "خیلی آسان",
    intervalLabelFa = "۱ هفته",
    intervalMillis = 7 * 24 * 60 * 60_000L,
    removesCard = false,
  ),
  DONE(
    boxLevel = 6,
    labelFa = "تمام",
    intervalLabelFa = "۳۰ روز",
    intervalMillis = 30L * 24 * 60 * 60_000L,
    removesCard = true,
  ),
}

data class SlideTimerSettings(
  val englishDurationSec: Int = 10,
  val gapDurationSec: Int = 5,
  val persianDurationSec: Int = 10,
  val selectedCategoryEn: String = ALL_CATEGORIES,
  val lastPromptId: Int = 1,
) {
  companion object {
    const val ALL_CATEGORIES = "All"
    const val MIN_SENTENCE_SEC = 5
    const val MAX_SENTENCE_SEC = 100
    const val MIN_GAP_SEC = 3
    const val MAX_GAP_SEC = 20
  }
}
