package com.hisnulmuslim.amharic

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hisnulmuslim.amharic.ui.screens.HomeTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Locale

/**
 * Captures the glass screens on a real device for CI, complementing the
 * `@Preview` set: these are the states only reachable by scrolling or typing,
 * plus the frozen headers that a static preview cannot really show.
 *
 * The CI script reruns this class with the system font scale at 1.3× and 2.0×
 * and again with the emulator in night mode, so the large-text and dark-glass
 * layouts get captured by the same code. Each PNG is named
 * `<state>-<light|dark>-<scale>x.png` in the app's external files `screenshots`
 * dir, which the workflow pulls and uploads.
 *
 * Screenshots are diagnostics, not assertions: a step that cannot reach its
 * screen is swallowed so the smoke tests keep their meaning, and whatever the
 * screen shows is still captured.
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTourTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val fontScale: String
        get() = String.format(Locale.US, "%.1f", rule.activity.resources.configuration.fontScale)

    /**
     * The app follows the system theme by default, so the configuration's night
     * mode is what `HisnulApp` resolved; the name keeps light and dark passes
     * from overwriting each other.
     */
    private val theme: String
        get() {
            val nightMode = rule.activity.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
            return if (nightMode == Configuration.UI_MODE_NIGHT_YES) "dark" else "light"
        }

    private fun awaitBook() {
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithText("የዕለት ተዕለት ዱዓዎችና ዚክሮች").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capture(name: String) {
        runCatching {
            val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
            val dir = InstrumentationRegistry.getInstrumentation()
                .targetContext.getExternalFilesDir("screenshots") ?: return
            File(dir, "$name-$theme-${fontScale}x.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    @Test
    fun captureHomeAndFrozenHeader() {
        awaitBook()
        rule.waitForIdle()
        capture("home")
        runCatching {
            rule.onNode(hasScrollToNodeAction())
                .performScrollToNode(hasText("ውዱእ ከመጀመሩ በፊት"))
        }
        rule.waitForIdle()
        capture("home-scrolled")
    }

    @Test
    fun captureSearchStates() {
        awaitBook()
        rule.onNodeWithTag(HomeTestTags.SEARCH).performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNode(hasSetTextAction()).performTextInput("አላህ")
        runCatching {
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithText("የፍለጋ ውጤቶች").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("search-results")

        runCatching {
            rule.onNode(hasSetTextAction()).performTextClearance()
            rule.onNode(hasSetTextAction()).performTextInput("ቁርአን")
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithText("የፍለጋ ውጤቶች").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("search-empty")
    }

    @Test
    fun captureCategoryAndFrozenHeader() {
        awaitBook()
        runCatching {
            rule.onNode(hasScrollToNodeAction())
                .performScrollToNode(hasText("8 ምዕራፍ"))
            rule.onNode(hasText("ንጽሕናና ልብስ") and hasText("8 ምዕራፍ")).performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithContentDescription("ተመለስ").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("category")
        runCatching {
            rule.onNode(hasScrollToNodeAction()).performTouchInput { swipeUp() }
        }
        rule.waitForIdle()
        capture("category-scrolled")
    }

    @Test
    fun captureChapterAndFrozenHeader() {
        awaitBook()
        runCatching {
            rule.onNodeWithTag(HomeTestTags.DAILY_DUA).performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithContentDescription("ተመለስ").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("chapter")
        runCatching {
            rule.onNode(hasScrollToNodeAction()).performTouchInput { swipeUp() }
        }
        rule.waitForIdle()
        capture("chapter-scrolled")
    }

    @Test
    fun captureFavouritesStates() {
        awaitBook()
        runCatching {
            rule.onNodeWithContentDescription("ተወዳጆች").performClick()
            rule.waitForIdle()
        }
        capture("favourites-empty")
    }

    @Test
    fun captureFavouritesWithADua() {
        awaitBook()
        runCatching {
            rule.onNodeWithTag(HomeTestTags.DAILY_DUA).performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithContentDescription("ወደ ተወዳጆች ጨምር").fetchSemanticsNodes().isNotEmpty()
            }
            rule.onAllNodesWithContentDescription("ወደ ተወዳጆች ጨምር")[0].performClick()
            rule.onNodeWithContentDescription("ተመለስ").performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithText("የዕለቱ ዱዓ").fetchSemanticsNodes().isNotEmpty()
            }
            rule.onNodeWithContentDescription("ተወዳጆች").performClick()
        }
        rule.waitForIdle()
        capture("favourites")
    }

    @Test
    fun captureSettings() {
        awaitBook()
        runCatching {
            rule.onNodeWithContentDescription("ቅንብሮች").performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithText("ተወዳጆችን አጽዳ").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("settings")
    }

    @Test
    fun captureTasbih() {
        awaitBook()
        runCatching {
            rule.onNodeWithText("ተስቢሕ ቆጣሪ", useUnmergedTree = true).performClick()
            rule.waitUntil(timeoutMillis = 40_000) {
                rule.onAllNodesWithText("ሱብሐናላህ").fetchSemanticsNodes().isNotEmpty()
            }
        }
        rule.waitForIdle()
        capture("tasbih")
    }
}
