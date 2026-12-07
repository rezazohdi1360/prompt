package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppLightColorScheme =
  lightColorScheme(
    primary = SapphireBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlue,
    onPrimaryContainer = Color.White,
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = GoldLight,
    onSecondaryContainer = DarkNavyText,
    tertiary = CyanGlow,
    onTertiary = DarkNavyText,
    background = DeepRoyalBlue,
    onBackground = Color.White,
    surface = EnglishCardBg,
    onSurface = DarkNavyText,
    surfaceVariant = PersianCardBg,
    onSurfaceVariant = MutedNavyText,
  )

private val AppDarkColorScheme =
  darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = SapphireBlue,
    onPrimaryContainer = Color.White,
    secondary = GoldBright,
    onSecondary = DarkNavyText,
    secondaryContainer = GoldDeep,
    onSecondaryContainer = Color.White,
    tertiary = CyanGlow,
    onTertiary = DarkNavyText,
    background = DeepRoyalBlue,
    onBackground = Color.White,
    surface = EnglishCardBg,
    onSurface = DarkNavyText,
    surfaceVariant = PersianCardBg,
    onSurfaceVariant = MutedNavyText,
  )

@Composable
fun PromptSlidesTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
