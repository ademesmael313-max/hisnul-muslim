package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.ui.theme.HisnulMuslimTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pixel baselines for the glass screens, committed under `app/src/test/screenshots`.
 *
 * These render the same bodies the `@Preview` set uses, on the JVM through
 * Robolectric, so no emulator is needed: the emulator tour shows the screens,
 * this test notices when they change. The states and scroll seeds mirror the
 * previews (Home 7, Category 4, Chapter 2, Favourites 3, two sheets) so a preview and a
 * baseline show the same thing.
 *
 * Record after an intentional UI change: `./gradlew recordRoborazziDebug`
 * Verify (CI runs this):                `./gradlew verifyRoborazziDebug`
 *
 * Plain `testDebugUnitTest` skips these tests, so a normal test run cannot
 * overwrite the committed baselines by accident.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-mdpi")
class GlassScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun capture(name: String, dark: Boolean, content: @Composable () -> Unit) {
        assumeTrue(
            "Screenshots render under recordRoborazziDebug / verifyRoborazziDebug",
            System.getProperty("roborazzi.test.record") == "true" ||
                System.getProperty("roborazzi.test.verify") == "true",
        )
        rule.setContent {
            HisnulMuslimTheme(darkTheme = dark) { content() }
        }
        rule.waitForIdle()
        val theme = if (dark) "dark" else "light"
        rule.onRoot().captureRoboImage("src/test/screenshots/$name-$theme.png")
    }

    // --- Home ---------------------------------------------------------------

    @Test
    fun homeLight() = capture("home", dark = false) { HomeGlassBody() }

    @Test
    fun homeDark() = capture("home", dark = true) { HomeGlassBody() }

    @Test
    fun homeScrolledLight() = capture("home-scrolled", dark = false) {
        HomeGlassBody(initialScrollIndex = 7)
    }

    @Test
    fun homeScrolledDark() = capture("home-scrolled", dark = true) {
        HomeGlassBody(initialScrollIndex = 7)
    }





    // --- Category -----------------------------------------------------------

    @Test
    fun categoryLight() = capture("category", dark = false) { CategoryGlassBody() }

    @Test
    fun categoryDark() = capture("category", dark = true) { CategoryGlassBody() }

    // --- Chapter ------------------------------------------------------------

    @Test
    fun chapterLight() = capture("chapter", dark = false) { ChapterGlassBody() }

    @Test
    fun chapterDark() = capture("chapter", dark = true) { ChapterGlassBody() }

    @Test
    fun chapterScrolledLight() = capture("chapter-scrolled", dark = false) {
        ChapterGlassBody(initialScrollIndex = 2)
    }

    @Test
    fun chapterScrolledDark() = capture("chapter-scrolled", dark = true) {
        ChapterGlassBody(initialScrollIndex = 2)
    }

    // --- Favourites ---------------------------------------------------------

    @Test
    fun favouritesLight() = capture("favourites", dark = false) { FavoritesGlassBody() }

    @Test
    fun favouritesDark() = capture("favourites", dark = true) { FavoritesGlassBody() }

    @Test
    fun favouritesScrolledLight() = capture("favourites-scrolled", dark = false) {
        FavoritesGlassBody(initialScrollIndex = 3)
    }

    @Test
    fun favouritesScrolledDark() = capture("favourites-scrolled", dark = true) {
        FavoritesGlassBody(initialScrollIndex = 3)
    }

    @Test
    fun favouritesEmptyLight() = capture("favourites-empty", dark = false) {
        FavoritesEmptyGlassBody()
    }

    @Test
    fun favouritesEmptyDark() = capture("favourites-empty", dark = true) {
        FavoritesEmptyGlassBody()
    }

    @Test
    fun displaySheetLight() = capture("sheet-display", dark = false) { DisplaySheetGlassBody() }

    @Test
    fun displaySheetDark() = capture("sheet-display", dark = true) { DisplaySheetGlassBody() }

    // --- RTL ----------------------------------------------------------------

    @Test
    fun homeRtl() = capture("home-rtl", dark = false) { HomeGlassRtlBody() }

    @Test
    fun chapterRtl() = capture("chapter-rtl", dark = false) { ChapterGlassRtlBody() }

    @Test
    fun searchSheetRtl() = capture("sheet-search-rtl", dark = false) { SearchSheetGlassRtlBody() }

    // --- Azkar session ------------------------------------------------------

    @Test
    fun azkarLight() = capture("azkar", dark = false) { AzkarGlassBody() }

    @Test
    fun azkarDark() = capture("azkar", dark = true) { AzkarGlassBody() }

    // --- Sheets -------------------------------------------------------------

    @Test
    fun searchSheetLight() = capture("sheet-search", dark = false) { SearchSheetGlassBody() }

    @Test
    fun searchSheetDark() = capture("sheet-search", dark = true) { SearchSheetGlassBody() }

    @Test
    fun favoritesSheetLight() = capture("sheet-favorites", dark = false) {
        FavoritesSheetGlassBody()
    }

    @Test
    fun favoritesSheetDark() = capture("sheet-favorites", dark = true) {
        FavoritesSheetGlassBody()
    }

    // --- Settings and tasbih ------------------------------------------------

    @Test
    fun settingsLight() = capture("settings", dark = false) { SettingsGlassBody() }

    @Test
    fun settingsDark() = capture("settings", dark = true) {
        // The dark theme also selects the dark option in the theme row.
        SettingsGlassBody(sampleSettings.copy(themeMode = AppSettings.THEME_DARK))
    }

    @Test
    fun tasbihLight() = capture("tasbih", dark = false) { TasbihGlassBody() }

    @Test
    fun tasbihDark() = capture("tasbih", dark = true) { TasbihGlassBody() }
}
