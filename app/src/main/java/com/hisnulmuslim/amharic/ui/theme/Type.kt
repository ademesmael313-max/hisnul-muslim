@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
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

/** Noto Serif Ethiopic (SIL OFL 1.1): the editorial voice — titles and numbers. */
val EthiopicSerif = FontFamily(
    Font(R.font.noto_serif_ethiopic_400, FontWeight.Normal),
    Font(R.font.noto_serif_ethiopic_600, FontWeight.SemiBold),
)

/** Noto Naskh Arabic (SIL OFL 1.1): the Arabic text inside the dua panels. */
val ArabicNaskh = FontFamily(
    Font(R.font.noto_naskh_arabic_400, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_600, FontWeight.SemiBold),
)

/**
 * Ethiopic sits high in its em box and carries its own vowel marks, so a line
 * height under ~1.45 clips or crowds them. Every style below is set with the
 * default line-height style that trims neither ascender nor descender.
 */
private val EthiopicLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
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
    lineHeightStyle = EthiopicLineHeight,
)

private fun editorial(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.SemiBold,
) = TextStyle(
    fontFamily = EthiopicSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = EthiopicLineHeight,
)

/**
 * One editorial scale: serif for display, headline and big numerals; sans for
 * everything a finger touches. Sizes step by ~1.2, never by four at once.
 */
val AppTypography = Typography(
    displayLarge = editorial(44, 56),
    displayMedium = editorial(36, 46),
    displaySmall = editorial(30, 40),
    headlineLarge = editorial(27, 37),
    headlineMedium = editorial(23, 33),
    headlineSmall = editorial(20, 30),
    titleLarge = ui(19, 28, FontWeight.SemiBold),
    titleMedium = ui(17, 26, FontWeight.SemiBold),
    titleSmall = ui(15, 23, FontWeight.SemiBold),
    bodyLarge = ui(16, 27),
    bodyMedium = ui(15, 25),
    bodySmall = ui(13, 21),
    labelLarge = ui(14, 21, FontWeight.SemiBold),
    labelMedium = ui(12, 18, FontWeight.Medium),
    labelSmall = ui(11, 17, FontWeight.Medium),
)

/**
 * The Arabic body style, independent of the Material scale. 1.95× line height
 * so harakat of one line never touch the next, trimmed on neither side so the
 * marks are inside the line box rather than clipped by it.
 */
fun arabicTextStyle(size: Float) = TextStyle(
    fontFamily = ArabicNaskh,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = (size * 1.95f).sp,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
    textAlign = TextAlign.Justify,
    textDirection = TextDirection.Rtl,
)

/** Small tabular numerals for chapter numbers and counters. */
val TabularNumberStyle = EthiopicSans.let {
    TextStyle(
        fontFamily = it,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    )
}
