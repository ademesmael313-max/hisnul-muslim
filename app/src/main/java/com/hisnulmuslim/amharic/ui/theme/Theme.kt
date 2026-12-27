package com.hisnulmuslim.amharic.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp

/**
 * Warm paper with ink on it: white cards, one emerald accent, one brass marker.
 * Structure comes from tone and a hairline, never from a shadow.
 */
private val LightColors = lightColorScheme(
    primary = PaperEmerald,
    onPrimary = Color(0xFFF7FAF8),
    primaryContainer = Color(0xFFE3EDE8),
    onPrimaryContainer = Color(0xFF0B2B22),
    secondary = PaperBrass,
    onSecondary = Color(0xFFFDFAF3),
    secondaryContainer = Color(0xFFF2E9D6),
    onSecondaryContainer = Color(0xFF33260A),
    // Tertiary is the same brass: the app has exactly one accent and one marker.
    tertiary = PaperBrass,
    onTertiary = Color(0xFFFDFAF3),
    tertiaryContainer = Color(0xFFF2E9D6),
    onTertiaryContainer = Color(0xFF33260A),
    background = PaperBackground,
    onBackground = PaperInk,
    surface = PaperSurface,
    onSurface = PaperInk,
    surfaceVariant = PaperRecessed,
    onSurfaceVariant = PaperInkSoft,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = PaperRecessed,
    surfaceContainer = Color(0xFFF7F4EF),
    surfaceContainerHigh = Color(0xFFF1EDE6),
    surfaceContainerHighest = Color(0xFFEBE7DF),
    outline = Color(0xFF8A877F),
    outlineVariant = HairlineLight,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

/** Deep charcoal, cream ink, the same two accents lifted for the dark. */
private val DarkColors = darkColorScheme(
    primary = CharcoalEmerald,
    onPrimary = Color(0xFF06251B),
    primaryContainer = Color(0xFF17332A),
    onPrimaryContainer = Color(0xFFB6E8D3),
    secondary = CharcoalBrass,
    onSecondary = Color(0xFF2A1F06),
    secondaryContainer = Color(0xFF33290F),
    onSecondaryContainer = Color(0xFFF0DDB0),
    tertiary = CharcoalBrass,
    onTertiary = Color(0xFF2A1F06),
    tertiaryContainer = Color(0xFF33290F),
    onTertiaryContainer = Color(0xFFF0DDB0),
    background = CharcoalBackground,
    onBackground = CharcoalInk,
    surface = CharcoalSurface,
    onSurface = CharcoalInk,
    surfaceVariant = CharcoalRecessed,
    onSurfaceVariant = CharcoalInkSoft,
    surfaceContainerLowest = Color(0xFF0B0C0B),
    surfaceContainerLow = CharcoalRecessed,
    surfaceContainer = Color(0xFF1A1D1B),
    surfaceContainerHigh = Color(0xFF212421),
    surfaceContainerHighest = Color(0xFF262A27),
    outline = Color(0xFF6E726D),
    outlineVariant = HairlineDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF4E1511),
    onErrorContainer = Color(0xFFFFDAD6),
)

/** The app's colour scheme for a theme, also used by the contrast test. */
internal fun appColorScheme(dark: Boolean): ColorScheme = if (dark) DarkColors else LightColors

/** Soft rectangles, not pills. A sheet gets the one deliberately large radius. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * True when the platform asks for less motion — the animator duration scale is
 * zero — or when we are inside an Android Studio preview, which never advances
 * the animation clock and would otherwise render mid-transition or blank.
 *
 * Read once per composition of the theme: the scale does not change while a
 * screen is open, and re-reading it per frame would cost more than it is worth.
 */
val LocalReducedMotion: ProvidableCompositionLocal<Boolean> =
    staticCompositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean {
    val inspection = LocalInspectionMode.current
    val context = LocalContext.current
    return remember(inspection, context) {
        inspection || animatorDurationScale(context) == 0f
    }
}

private fun animatorDurationScale(context: Context): Float = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
}.getOrDefault(1f)

/** The app's theme. Use this; [HisnulMuslimTheme] is the historical name. */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    androidx.compose.runtime.CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = appColorScheme(darkTheme),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

@Composable
fun HisnulMuslimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) = AppTheme(darkTheme = darkTheme, content = content)
