package com.hisnulmuslim.amharic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hisnulmuslim.amharic.ui.screens.HomeTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test: launches the real app and checks that the bundled book
 * renders, that search works and that navigation + bookmarks work.
 */
@RunWith(AndroidJUnit4::class)
class AppSmokeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    /** The book is parsed off the main thread, so wait for the home screen first. */
    private fun awaitBook() {
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithText("የዕለት ተዕለት ዱዓዎችና ዚክሮች").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun homeScreenRendersBook() {
        awaitBook()
        rule.onNodeWithText("ሂስኑል ሙስሊም").assertIsDisplayed()
        // The subtitle recurs (header, azkar card, category card), so take the first.
        rule.onAllNodesWithText("የዕለት ተዕለት ዱዓዎችና ዚክሮች")[0].assertIsDisplayed()
        // The daily dua sits below the fold once a resume panel is present
        // (the tour leaves reading progress behind), so scroll to it first.
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("የዕለቱ ዱዓ"))
        rule.onNodeWithText("የዕለቱ ዱዓ").assertIsDisplayed()
    }

    @Test
    fun searchFindsDuas() {
        awaitBook()
        // Home carries a search pill, not a field: the pill raises the search sheet.
        rule.onNodeWithTag(HomeTestTags.SEARCH).performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNode(hasSetTextAction()).performTextInput("አላህ")
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithText("የፍለጋ ውጤቶች").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("የፍለጋ ውጤቶች").assertIsDisplayed()
    }

    @Test
    fun openCategoryFromHomeGridShowsItsChapters() {
        awaitBook()
        // The category grid sits below the dua of the day; its "ንጽሕናና ልብስ" card
        // (8 chapters, 11 duas) is the one place that shows both texts, unlike
        // the filter pill that repeats the title alone.
        rule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("8 ምዕራፍ"))
        rule.onNode(hasText("ንጽሕናና ልብስ") and hasText("8 ምዕራፍ")).performClick()

        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithContentDescription("ተመለስ").fetchSemanticsNodes().isNotEmpty()
        }
        // The header summarises the category, and its chapters follow in the card.
        rule.onNodeWithText("8 ምዕራፍ · 11 ዱዓ").assertIsDisplayed()
        rule.onAllNodesWithText("ልብስ ሲለብስ")[0].assertIsDisplayed()
        rule.onNodeWithText("ውዱእን ከጨረሰ በኋላ").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun openChapterFromDuaOfTheDay() {
        awaitBook()
        rule.onNodeWithTag(HomeTestTags.DAILY_DUA).performClick()
        // The chapter screen always shows a back arrow in its app bar.
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithContentDescription("ተመለስ").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithContentDescription("ተመለስ")[0].assertIsDisplayed()
        // …and at least one dua card with its favourite button.
        rule.onAllNodesWithContentDescription("ወደ ተወዳጆች ጨምር")[0].assertIsDisplayed()
    }

    @Test
    fun bookmarkADua() {
        awaitBook()
        rule.onNodeWithTag(HomeTestTags.DAILY_DUA).performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithContentDescription("ወደ ተወዳጆች ጨምር").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithContentDescription("ወደ ተወዳጆች ጨምር")[0].performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithContentDescription("ከተወዳጆች አስወግድ").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun destructiveSettingsAskForConfirmation() {
        awaitBook()
        rule.onNodeWithContentDescription("ቅንብሮች").performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithText("ተወዳጆችን አጽዳ").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("ተወዳጆችን አጽዳ").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithText("ተወዳጆችን አጽዳ?").fetchSemanticsNodes().isNotEmpty()
        }
        // Cancel keeps everything as it is.
        rule.onNodeWithText("ተወው").performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithText("ተወዳጆችን አጽዳ?").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun tasbihScreenOpens() {
        awaitBook()
        // The extended FAB label lives in the unmerged tree.
        rule.onNodeWithText("ተስቢሕ ቆጣሪ", useUnmergedTree = true).performClick()
        rule.waitUntil(timeoutMillis = 40_000) {
            rule.onAllNodesWithText("ሱብሐናላህ").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText("ሱብሐናላህ")[0].assertIsDisplayed()
    }
}
