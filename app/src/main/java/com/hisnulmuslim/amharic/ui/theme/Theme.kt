package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color(0xFFF3FBF6),
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = Color(0xFF00281C),
    secondary = Color(0xFF7A5C13),
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Gold,
    onTertiary = Color(0xFF261A00),
    background = Sand,
    onBackground = Ink,
    surface = SandSurface,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEFE8DA),
    onSurfaceVariant = InkSoft,
    outline = Color(0xFF8C948D),
    outlineVariant = Color(0xFFDED4C0),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = MintDeep,
    primaryContainer = Color(0xFF0C4B3A),
    onPrimaryContainer = Color(0xFFB9EED8),
    secondary = Color(0xFFE8C87A),
    onSecondary = Color(0xFF3A2E00),
    secondaryContainer = Color(0xFF544419),
    onSecondaryContainer = Color(0xFFFFE9B0),
    tertiary = GoldBright,
    onTertiary = Color(0xFF261A00),
    background = NightBackground,
    onBackground = Cream,
    surface = NightSurface,
    onSurface = Cream,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = CreamSoft,
    outline = Color(0xFF7E8C84),
    outlineVariant = Color(0xFF2C3B33),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF4E1511),
    onErrorContainer = Color(0xFFFFDAD6),
)

/** The app's colour scheme for a theme, also used by the glass contrast test. */
internal fun appColorScheme(dark: Boolean): ColorScheme = if (dark) DarkColors else LightColors

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun HisnulMuslimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = appColorScheme(darkTheme),
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
