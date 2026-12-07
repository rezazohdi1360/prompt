package com.example

import com.example.data.model.LeitnerOption
import com.example.data.model.SlideTimerSettings
import com.example.data.parser.PromptParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `parses all 3000 bilingual prompts from bundled asset`() {
    val assetFile =
      listOf(
        File("src/main/assets/prompts_3000.txt"),
        File("app/src/main/assets/prompts_3000.txt"),
      ).first { it.exists() }

    val slides = assetFile.inputStream().use { PromptParser.parse(it) }
    assertEquals(3000, slides.size)
    assertEquals(1, slides.first().id)
    assertTrue(slides.first().englishText.startsWith("Design a minimalist home screen"))
    assertTrue(slides.first().persianText.contains("فیتنس"))
    assertEquals(3000, slides.last().id)
    assertEquals("Educational", slides.last().categoryEn)
    assertEquals("آموزشی", slides.last().categoryFa)
  }

  @Test
  fun `leitner options follow right to left intervals and removal`() {
    val options = LeitnerOption.entries
    assertEquals(6, options.size)
    assertEquals("خیلی سخت", options[0].labelFa)
    assertEquals("۱ دقیقه", options[0].intervalLabelFa)
    assertEquals(60_000L, options[0].intervalMillis)
    assertFalse(options[0].removesCard)

    assertEquals("سخت", options[1].labelFa)
    assertEquals("۵ دقیقه", options[1].intervalLabelFa)

    assertEquals("نیمه سخت", options[2].labelFa)
    assertEquals("۱ روز", options[2].intervalLabelFa)

    assertEquals("آسان", options[3].labelFa)
    assertEquals("۳ روز", options[3].intervalLabelFa)

    assertEquals("خیلی آسان", options[4].labelFa)
    assertEquals("۱ هفته", options[4].intervalLabelFa)

    assertEquals("تمام", options[5].labelFa)
    assertEquals("۳۰ روز", options[5].intervalLabelFa)
    assertTrue(options[5].removesCard)
  }

  @Test
  fun `timer setting bounds match specification`() {
    assertEquals(5, SlideTimerSettings.MIN_SENTENCE_SEC)
    assertEquals(100, SlideTimerSettings.MAX_SENTENCE_SEC)
    assertEquals(3, SlideTimerSettings.MIN_GAP_SEC)
    assertEquals(20, SlideTimerSettings.MAX_GAP_SEC)
  }
}
