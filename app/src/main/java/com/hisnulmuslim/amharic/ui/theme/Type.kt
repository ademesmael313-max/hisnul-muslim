package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.hisnulmuslim.amharic.R

/**
 * Noto Sans Ethiopic (SIL OFL 1.1) with its four real weights. Shipping the
 * static cuts matters: a single file registered at four weights gives no bold.
 */
val EthiopicSans = FontFamily(
    Font(R.font.noto_sans_ethiopic_400, FontWeight.Normal),
    Font(R.font.noto_sans_ethiopic_500, FontWeight.Medium),
    Font(R.font.noto_sans_ethiopic_600, FontWeight.SemiBold),
    Font(R.font.noto_sans_ethiopic_700, FontWeight.Bold),
)

/** Noto Serif Ethiopic (SIL OFL 1.1): headings, the app name and big numbers. */
val EthiopicSerif = FontFamily(
    Font(R.font.noto_serif_ethiopic_400, FontWeight.Normal),
    Font(R.font.noto_serif_ethiopic_600, FontWeight.SemiBold),
)

/** Noto Naskh Arabic (SIL OFL 1.1): the Arabic text inside the dua panels. */
val ArabicNaskh = FontFamily(
    Font(R.font.noto_naskh_arabic_400, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_600, FontWeight.SemiBold),
)

private fun ui(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
) = TextStyle(
    fontFamily = EthiopicSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

private fun display(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.SemiBold,
) = TextStyle(
    fontFamily = EthiopicSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

val AppTypography = Typography(
    displayLarge = display(40, 54, FontWeight.SemiBold),
    displayMedium = display(34, 46, FontWeight.SemiBold),
    displaySmall = display(29, 40, FontWeight.SemiBold),
    headlineLarge = display(26, 38, FontWeight.SemiBold),
    headlineMedium = display(23, 34, FontWeight.SemiBold),
    headlineSmall = display(20, 31, FontWeight.SemiBold),
    titleLarge = ui(19, 29, FontWeight.SemiBold),
    titleMedium = ui(17, 27, FontWeight.SemiBold),
    titleSmall = ui(15, 24, FontWeight.SemiBold),
    bodyLarge = ui(16, 28),
    bodyMedium = ui(15, 26),
    bodySmall = ui(13, 22),
    labelLarge = ui(14, 22, FontWeight.SemiBold),
    labelMedium = ui(12, 19, FontWeight.Medium),
    labelSmall = ui(11, 18, FontWeight.Medium),
)

/** The Arabic body style, independent of the Material scale. */
fun arabicTextStyle(size: Float) = TextStyle(
    fontFamily = ArabicNaskh,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = (size * 1.95f).sp,
    textAlign = TextAlign.Justify,
    textDirection = TextDirection.Rtl,
)
