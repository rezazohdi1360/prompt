package com.example.data.parser

import com.example.data.model.PromptSlide
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

object PromptParser {
  private val categoryRegex = Regex("""^#\s*Category\s+\d+:\s*(.+?)\s*/\s*(.+?)\s*$""")
  private val promptRegex = Regex("""^\s*(\d+)\.\s+(.+)$""")

  fun parse(inputStream: InputStream): List<PromptSlide> {
    val slides = ArrayList<PromptSlide>(3000)
    BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
      var currentCategoryEn = "General"
      var currentCategoryFa = "عمومی"
      var pendingId: Int? = null
      var pendingEnglish: String? = null

      reader.forEachLine { rawLine ->
        val line = rawLine.trim()
        if (line.isEmpty()) return@forEachLine

        val categoryMatch = categoryRegex.matchEntire(line)
        if (categoryMatch != null) {
          currentCategoryEn = categoryMatch.groupValues[1].trim()
          currentCategoryFa = categoryMatch.groupValues[2].trim()
          pendingId = null
          pendingEnglish = null
          return@forEachLine
        }

        if (line.startsWith("=") || line.startsWith("#")) {
          return@forEachLine
        }

        val promptMatch = promptRegex.matchEntire(line)
        if (promptMatch != null) {
          val id = promptMatch.groupValues[1].toIntOrNull()
          val english = promptMatch.groupValues[2].trim()
          if (id != null && english.isNotEmpty()) {
            pendingId = id
            pendingEnglish = english
          }
          return@forEachLine
        }

        val activeId = pendingId
        val activeEnglish = pendingEnglish
        if (activeId != null && activeEnglish != null) {
          slides.add(
            PromptSlide(
              id = activeId,
              categoryEn = currentCategoryEn,
              categoryFa = currentCategoryFa,
              englishText = activeEnglish,
              persianText = line,
            )
          )
          pendingId = null
          pendingEnglish = null
        }
      }
    }
    return slides
  }
}
