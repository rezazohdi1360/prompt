package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun RoyalSlideBackdrop(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    // Base rich royal blue gradient
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(DeepRoyalBlue, SapphireBlue, ElectricBlue, SapphireBlue, DeepRoyalBlue)
        )
    )

    // Subtle radial AI glow top-right
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(CyanGlow.copy(alpha = 0.28f), Color.Transparent),
          center = Offset(w * 0.85f, h * 0.12f),
          radius = w * 0.55f,
        ),
      center = Offset(w * 0.85f, h * 0.12f),
      radius = w * 0.55f,
    )

    // Top golden swoosh ribbon matching Figure 01
    val topWave =
      Path().apply {
        moveTo(0f, h * 0.16f)
        cubicTo(w * 0.35f, h * 0.10f, w * 0.65f, h * 0.21f, w, h * 0.13f)
      }
    drawPath(
      path = topWave,
      brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldLight, GoldDeep)),
      style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
    )

    // Bottom golden swoosh ribbon
    val bottomWave =
      Path().apply {
        moveTo(0f, h * 0.89f)
        cubicTo(w * 0.32f, h * 0.84f, w * 0.68f, h * 0.95f, w, h * 0.88f)
      }
    drawPath(
      path = bottomWave,
      brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldLight, GoldDeep)),
      style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
    )
  }
}

/**
 * Compact header artwork inspired by Figure 01 (Laptop + AI Brain hologram).
 */
@Composable
fun SlideHeroEmblems(
  categoryFa: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Left: Laptop + AI Spark emblem
    Box(
      modifier =
        Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.linearGradient(
              listOf(SapphireBlue.copy(alpha = 0.85f), DeepRoyalBlue.copy(alpha = 0.9f))
            )
          )
          .border(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright)),
            shape = RoundedCornerShape(14.dp),
          )
          .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.LaptopMac,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = GoldBright,
          modifier = Modifier.size(16.dp),
        )
      }
    }

    // Center: Category pill
    Box(
      modifier =
        Modifier
          .weight(1f, fill = false)
          .padding(horizontal = 8.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(DeepRoyalBlue.copy(alpha = 0.65f))
          .border(1.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
          .padding(horizontal = 12.dp, vertical = 5.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = categoryFa,
        color = GoldLight,
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        maxLines = 1,
      )
    }

    // Right: Glowing AI Brain emblem
    Box(
      modifier =
        Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.linearGradient(
              listOf(DeepRoyalBlue.copy(alpha = 0.9f), ElectricBlue.copy(alpha = 0.75f))
            )
          )
          .border(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(listOf(CyanGlow, GoldBright)),
            shape = RoundedCornerShape(14.dp),
          )
          .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = "AI",
          color = CyanGlow,
          fontFamily = VazirmatnFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 13.sp,
        )
        Icon(
          imageVector = Icons.Rounded.Psychology,
          contentDescription = null,
          tint = GoldLight,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

/**
 * Center royal-blue & gold oval open-book divider badge matching Figure 01.
 */
@Composable
fun OpenBookDividerBadge(modifier: Modifier = Modifier) {
  Box(
    modifier =
      modifier
        .shadow(6.dp, RoundedCornerShape(50))
        .width(74.dp)
        .height(40.dp)
        .clip(RoundedCornerShape(50))
        .background(Brush.verticalGradient(listOf(ElectricBlue, DeepRoyalBlue)))
        .border(
          width = 2.dp,
          brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldDeep)),
          shape = RoundedCornerShape(50),
        ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.MenuBook,
      contentDescription = stringResource(R.string.cd_open_book),
      tint = Color.White,
      modifier = Modifier.size(22.dp),
    )
  }
}

/**
 * Circular blue/gold number badge ("1.") matching Figure 01.
 */
@Composable
fun PromptNumberBadge(
  number: Int,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .shadow(4.dp, CircleShape)
        .size(44.dp)
        .clip(CircleShape)
        .background(Brush.verticalGradient(listOf(ElectricBlue, SapphireBlue, DeepRoyalBlue)))
        .border(
          width = 2.dp,
          brush = Brush.linearGradient(listOf(GoldBright, GoldDeep)),
          shape = CircleShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "$number.",
      color = Color.White,
      fontFamily = VazirmatnFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = if (number >= 1000) 12.sp else if (number >= 100) 13.sp else 16.sp,
      maxLines = 1,
    )
  }
}
