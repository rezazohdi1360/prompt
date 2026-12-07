package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LeitnerOption
import com.example.data.model.PromptSlide
import com.example.data.model.SlideTimerSettings
import com.example.ui.LeitnerStats
import com.example.ui.theme.DarkNavyText
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnglishCardBg
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.MutedNavyText
import com.example.ui.theme.NavPrevRed
import com.example.ui.theme.PersianCardBg
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SlideSettingsBottomSheet(
  settings: SlideTimerSettings,
  categories: List<Pair<String, String>>,
  onDismiss: () -> Unit,
  onSaveTimers: (englishSec: Int, gapSec: Int, persianSec: Int) -> Unit,
  onSelectCategory: (String) -> Unit,
  onJumpToPrompt: (Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var englishSec by remember(settings.englishDurationSec) {
    mutableFloatStateOf(settings.englishDurationSec.toFloat())
  }
  var gapSec by remember(settings.gapDurationSec) {
    mutableFloatStateOf(settings.gapDurationSec.toFloat())
  }
  var persianSec by remember(settings.persianDurationSec) {
    mutableFloatStateOf(settings.persianDurationSec.toFloat())
  }
  var jumpInput by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = EnglishCardBg,
    contentColor = DarkNavyText,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = SapphireBlue,
          )
          Text(
            text = stringResource(R.string.settings_title),
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DarkNavyText,
          )
        }

        // English duration slider: 5..100 sec
        TimerSliderControl(
          title = stringResource(R.string.settings_english_duration),
          valueSec = englishSec.roundToInt(),
          minSec = SlideTimerSettings.MIN_SENTENCE_SEC,
          maxSec = SlideTimerSettings.MAX_SENTENCE_SEC,
          onValueChange = { englishSec = it },
          testTag = "slider_english_duration",
        )

        // Gap duration slider: 3..20 sec
        TimerSliderControl(
          title = stringResource(R.string.settings_gap_duration),
          valueSec = gapSec.roundToInt(),
          minSec = SlideTimerSettings.MIN_GAP_SEC,
          maxSec = SlideTimerSettings.MAX_GAP_SEC,
          onValueChange = { gapSec = it },
          testTag = "slider_gap_duration",
        )

        // Persian duration slider: 5..100 sec
        TimerSliderControl(
          title = stringResource(R.string.settings_persian_duration),
          valueSec = persianSec.roundToInt(),
          minSec = SlideTimerSettings.MIN_SENTENCE_SEC,
          maxSec = SlideTimerSettings.MAX_SENTENCE_SEC,
          onValueChange = { persianSec = it },
          testTag = "slider_persian_duration",
        )

        Button(
          onClick = {
            onSaveTimers(englishSec.roundToInt(), gapSec.roundToInt(), persianSec.roundToInt())
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_timers_button"),
        ) {
          Text(
            text = "ذخیره زمان‌بندی اسلایدها",
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
          )
        }

        HorizontalDivider(color = GoldDeep.copy(alpha = 0.25f))

        // Jump to prompt number
        Text(
          text = stringResource(R.string.settings_jump_to),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = jumpInput,
            onValueChange = { input -> jumpInput = input.filter { it.isDigit() }.take(4) },
            placeholder = { Text("مثلاً ۱۲۰ (از ۱ تا ۳۰۰۰)", fontFamily = VazirmatnFontFamily) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).testTag("jump_number_input"),
          )
          Button(
            onClick = {
              val target = jumpInput.toIntOrNull()
              if (target != null && target in 1..3000) {
                onJumpToPrompt(target)
                onDismiss()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            modifier = Modifier.heightIn(min = 48.dp).testTag("jump_confirm_button"),
          ) {
            Text("برو", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
          }
        }

        HorizontalDivider(color = GoldDeep.copy(alpha = 0.25f))

        // Category Filter
        Text(
          text = stringResource(R.string.settings_category_filter),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = settings.selectedCategoryEn == SlideTimerSettings.ALL_CATEGORIES,
            onClick = { onSelectCategory(SlideTimerSettings.ALL_CATEGORIES) },
            label = {
              Text("همه (۳۰۰۰)", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = SapphireBlue,
                selectedLabelColor = Color.White,
              ),
          )
          categories.forEach { (catEn, catFa) ->
            FilterChip(
              selected = settings.selectedCategoryEn == catEn,
              onClick = { onSelectCategory(catEn) },
              label = { Text(catFa, fontFamily = VazirmatnFontFamily, fontSize = 12.sp) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = SapphireBlue,
                  selectedLabelColor = Color.White,
                ),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun TimerSliderControl(
  title: String,
  valueSec: Int,
  minSec: Int,
  maxSec: Int,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = title,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = DarkNavyText,
      )
      Surface(
        color = SapphireBlue,
        contentColor = Color.White,
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = "$valueSec ثانیه",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
    Slider(
      value = valueSec.toFloat(),
      onValueChange = onValueChange,
      valueRange = minSec.toFloat()..maxSec.toFloat(),
      colors =
        SliderDefaults.colors(
          thumbColor = SapphireBlue,
          activeTrackColor = ElectricBlue,
          inactiveTrackColor = Color(0xFFD5E1F7),
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeitnerStatsBottomSheet(
  stats: LeitnerStats,
  removedPrompts: List<PromptSlide>,
  onDismiss: () -> Unit,
  onRestorePrompt: (Int) -> Unit,
  onResetAll: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showResetConfirm by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = PersianCardBg,
    contentColor = DarkNavyText,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.stats_title),
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = DarkNavyText,
        )

        // Summary Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatPill("کل پرامپت‌ها", stats.totalPrompts.toString(), SapphireBlue, Modifier.weight(1f))
          StatPill("سررسید مرور", stats.dueNowCount.toString(), ElectricBlue, Modifier.weight(1f))
          StatPill("تکمیل و حذف‌شده", stats.removedCount.toString(), GoldDeep, Modifier.weight(1f))
        }

        // Box Breakdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LeitnerOption.entries.forEach { option ->
            val (bg, _) = leitnerColors(option)
            val count = stats.boxCounts[option.boxLevel] ?: 0
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(bg))
                Text(
                  text = "${option.labelFa} (${option.intervalLabelFa})",
                  fontFamily = VazirmatnFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 13.sp,
                )
              }
              Text(
                text = "$count جمله",
                fontFamily = VazirmatnFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = DarkNavyText,
              )
            }
          }
        }

        HorizontalDivider()

        Text(
          text = "جملات حذف‌شده (جعبه ۳۰ روز): ${removedPrompts.size}",
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )

        if (removedPrompts.isEmpty()) {
          Text(
            text = "هنوز جمله‌ای به مرحله تمام (۳۰ روز) نرسیده است.",
            fontFamily = VazirmatnFontFamily,
            fontSize = 13.sp,
            color = MutedNavyText,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(removedPrompts, key = { it.id }) { slide ->
              Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "#${slide.id} • ${slide.persianText}",
                      fontFamily = VazirmatnFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = slide.englishText,
                      fontFamily = VazirmatnFontFamily,
                      fontSize = 11.sp,
                      color = MutedNavyText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  TextButton(onClick = { onRestorePrompt(slide.id) }) {
                    Icon(
                      imageVector = Icons.Rounded.Restore,
                      contentDescription = "بازگردانی",
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("بازگردانی", fontFamily = VazirmatnFontFamily, fontSize = 12.sp)
                  }
                }
              }
            }
          }
        }

        OutlinedButton(
          onClick = { showResetConfirm = true },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NavPrevRed),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_reset_leitner),
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = {
        Text("بازنشانی جعبه لایتنر؟", fontFamily = VazirmatnFontFamily, fontWeight = FontWeight.Bold)
      },
      text = {
        Text(
          "تمام سوابق مرور و جملات حذف‌شده به حالت اولیه بازمی‌گردند.",
          fontFamily = VazirmatnFontFamily,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showResetConfirm = false
            onResetAll()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NavPrevRed),
        ) {
          Text("بازنشانی", fontFamily = VazirmatnFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) {
          Text("انصراف", fontFamily = VazirmatnFontFamily)
        }
      },
    )
  }
}

@Composable
private fun StatPill(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = color.copy(alpha = 0.12f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        color = color,
      )
      Text(
        text = label,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = DarkNavyText,
        maxLines = 1,
      )
    }
  }
}
