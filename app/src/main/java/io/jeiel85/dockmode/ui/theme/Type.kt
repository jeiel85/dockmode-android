@file:OptIn(ExperimentalTextApi::class)

package io.jeiel85.dockmode.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.jeiel85.dockmode.R

private fun pretendard(weight: Int) = Font(
    resId = R.font.pretendard,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Pretendard = FontFamily(pretendard(400), pretendard(500), pretendard(600), pretendard(700), pretendard(800))

val Outfit = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit_bold, FontWeight.Bold),
)

/** Korean lines break between words, not in the middle of one (where the system supports it). */
val KeepWords = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase)

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight, tracking: TextUnit = (-0.01).em) = TextStyle(
    fontFamily = Pretendard,
    fontWeight = weight,
    fontSize = size,
    lineHeight = line,
    letterSpacing = tracking,
    lineBreak = KeepWords,
)

val DockModeTypography = Typography(
    headlineLarge = style(30.sp, 38.sp, FontWeight.Bold, (-0.02).em),
    headlineMedium = style(24.sp, 32.sp, FontWeight.Bold, (-0.02).em),
    titleLarge = style(20.sp, 28.sp, FontWeight.Bold),
    titleMedium = style(17.sp, 24.sp, FontWeight.SemiBold),
    titleSmall = style(15.sp, 20.sp, FontWeight.SemiBold),
    bodyLarge = style(16.sp, 24.sp, FontWeight.Normal),
    bodyMedium = style(14.sp, 21.sp, FontWeight.Normal),
    bodySmall = style(13.sp, 19.sp, FontWeight.Normal),
    labelLarge = style(15.sp, 20.sp, FontWeight.SemiBold),
    labelMedium = style(13.sp, 18.sp, FontWeight.Medium),
    labelSmall = style(12.sp, 16.sp, FontWeight.Medium),
)
