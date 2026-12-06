package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.ui.graphics.Color

val Emerald = Color(0xFF0E5A46)
val EmeraldDeep = Color(0xFF07382B)
val EmeraldSoft = Color(0xFFD6EDE3)
val Gold = Color(0xFFC9A227)
val GoldSoft = Color(0xFFF6E7C1)
val Sand = Color(0xFFF7F2E7)
val SandSurface = Color(0xFFFFFBF3)
val Ink = Color(0xFF1B211E)
val InkSoft = Color(0xFF4A5550)

val NightBackground = Color(0xFF0E1613)
val NightSurface = Color(0xFF16211C)
val NightSurfaceHigh = Color(0xFF1E2C26)
val Mint = Color(0xFF8FD9BC)
val MintDeep = Color(0xFF00382A)
val Cream = Color(0xFFE8EFE9)
val CreamSoft = Color(0xFFB9C7BF)

/**
 * Soft two-colour accents (icon tint, card container) used to tell the
 * categories apart. Cycled by index so adding a category needs no new code.
 */
private val AccentsLight = listOf(
    Color(0xFF0E5A46) to Color(0xFFDBF0E7),
    Color(0xFF8A5A00) to Color(0xFFFCEDC9),
    Color(0xFF1F5B8F) to Color(0xFFDDECF9),
    Color(0xFF7A3E8F) to Color(0xFFF1E2F6),
    Color(0xFFA63B2E) to Color(0xFFFBE2DD),
    Color(0xFF3C6E47) to Color(0xFFE3F1E4),
    Color(0xFF6B5B00) to Color(0xFFF4F0D1),
)

private val AccentsDark = listOf(
    Color(0xFF9FE3C6) to Color(0xFF123B2D),
    Color(0xFFF1CE86) to Color(0xFF3A2F12),
    Color(0xFFA9CDF0) to Color(0xFF162D43),
    Color(0xFFDDB6EC) to Color(0xFF32233B),
    Color(0xFFF3B5AA) to Color(0xFF44251F),
    Color(0xFFB2DCBA) to Color(0xFF1D3621),
    Color(0xFFE3D68F) to Color(0xFF363114),
)

fun categoryAccent(index: Int, light: Boolean): Pair<Color, Color> {
    val palette = if (light) AccentsLight else AccentsDark
    return palette[index.mod(palette.size)]
}
