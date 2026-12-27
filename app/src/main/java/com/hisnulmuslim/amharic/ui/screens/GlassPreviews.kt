package com.hisnulmuslim.amharic.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.DuaSheetFrame
import com.hisnulmuslim.amharic.ui.sheets.DisplaySheetBody
import com.hisnulmuslim.amharic.ui.sheets.FavoritesSheetBody
import com.hisnulmuslim.amharic.ui.sheets.SearchSheetBody
import com.hisnulmuslim.amharic.ui.theme.HisnulMuslimTheme

// --- Sample data -------------------------------------------------------------
// Kept local to the previews: it never touches the bundled JSON asset, so the
// previews stay independent of the Amharic content pipeline.

private const val SAMPLE_DAILY = "daily"
private const val SAMPLE_PURITY = "purity"
private const val SAMPLE_TRAVEL = "travel"

private fun sampleDua(
    id: Int,
    chapterId: Int,
    chapterTitle: String,
    categoryId: String,
    repeat: Int = 1,
): Dua = Dua(
    id = id,
    arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
    amharic = "አላህ ጥራት ይገባው፤ ምስጋናም ለእሱ ነው። አላህ ጥራት ይገባው፤ እሱም ታላቅ ነው።",
    transliteration = "ሱብሐነላሂ ወቢሕምዲሂ፣ ሱብሐነላሂል ዐዚም።",
    repeat = repeat,
    chapterId = chapterId,
    chapterTitle = chapterTitle,
    categoryId = categoryId,
)

private val sampleBook: DuaBook = run {
    val morning = "የጠዋትና የማታ ዚክር"
    val waking = "ከእንቅልፍ ሲነሳ"
    val wudu = "ውዱእ ከመጀመሩ በፊት"
    val journey = "ወደ ጉዞ ሲዘጋጅ"

    val chapters = listOf(
        Chapter(
            id = 1,
            title = morning,
            categoryId = SAMPLE_DAILY,
            order = 0,
            duas = listOf(
                sampleDua(1, 1, morning, SAMPLE_DAILY, repeat = 3),
                sampleDua(2, 1, morning, SAMPLE_DAILY),
            ),
        ),
        Chapter(
            id = 2,
            title = waking,
            categoryId = SAMPLE_DAILY,
            order = 1,
            duas = listOf(sampleDua(3, 2, waking, SAMPLE_DAILY)),
        ),
        Chapter(
            id = 3,
            title = wudu,
            categoryId = SAMPLE_PURITY,
            order = 2,
            duas = listOf(sampleDua(4, 3, wudu, SAMPLE_PURITY)),
        ),
        Chapter(
            id = 4,
            title = journey,
            categoryId = SAMPLE_TRAVEL,
            order = 3,
            duas = listOf(sampleDua(5, 4, journey, SAMPLE_TRAVEL, repeat = 7)),
        ),
    )

    DuaBook(
        categories = listOf(
            Category(
                id = SAMPLE_DAILY,
                title = "የዕለት ተዕለት ዱዓዎችና ዚክሮች",
                description = "ጠዋትና ማታ፣ ከእንቅልፍ ሲነሳ እና ሲተኛ የሚባሉ ዚክሮች።",
                icon = "WbSunny",
            ),
            Category(
                id = SAMPLE_PURITY,
                title = "ንጽሕናና ልብስ",
                description = "ከውዱእና ከልብስ ጋር የተያያዙ ዱዓዎች።",
                icon = "Opacity",
            ),
            Category(
                id = SAMPLE_TRAVEL,
                title = "ጉዞና መንገድ",
                description = "ቤት ሲለቁና ወደ ጉዞ ሲዘጋጁ የሚባሉ ዱዓዎች።",
                icon = "Flight",
            ),
        ),
        chapters = chapters,
    )
}

internal val sampleSettings = AppSettings(
    arabicSize = 24f,
    amharicSize = 16f,
    favorites = setOf(1),
    counters = mapOf(1 to 2),
    // A session part-way through: one dua finished, one started.
    azkarCounts = mapOf(92 to 10, 76 to 1),
    // Reading stopped one dua into the first chapter: the resume panel.
    lastChapterId = sampleBook.chapters.first().id,
    lastChapterIndex = 1,
)

/** Three favourites across two chapters, so section headers and group spacing show. */
private val sampleFavorites = sampleSettings.copy(
    favorites = setOf(1, 3, 5),
    counters = mapOf(1 to 2, 5 to 7),
)

private val emptySettings = sampleSettings.copy(favorites = emptySet(), counters = emptyMap())

// A deliberately long du'a, used by the large-text previews. The short sample
// above fits on a couple of lines even at 2.0×, so it never exercises wrapping,
// ellipsis or the space a real Amharic translation takes.
private const val LONG_ARABIC =
    "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي، اللَّهُمَّ احْفَظْنِي مِنْ بَيْنِ يَدَيَّ وَمِنْ خَلْفِي وَعَنْ يَمِينِي وَعَنْ شِمَالِي وَمِنْ فَوْقِي"

private const val LONG_AMHARIC =
    "አላህ ሆይ፣ በቅርቢቱ ዓለምና በመጨረሻይቱ ዓለም ጤናን እንለምንሃለን። አላህ ሆይ፣ በዱንያዬና በአኺራዬ፣ በሃይማኖቴና በቤተሰቤ ላይ ይቅርታንና ጤናን እንለምንሃለን። አላህ ሆይ፣ ከፊቴና ከኋላዬ፣ ከቀኜና ከግራዬ፣ ከላዬም ጠብቀኝ፤ በአንተ ብቻ እንጠጋ።"

private const val LONG_TRANSLITERATION =
    "አላሁመ ኢንኒ አስአሉከል ዐፊያተ ፊድ ዱንያ ወል አኺራ፣ አላሁመ ኢንኒ አስአሉከል ዐፍወ ወል ዐፊያተ ፊ ዲኒ ወ ዱንያየ ወ አህሊ ወ ማሊ፣ አላሁመሕፈዝኒ ሚን በይነ የደየ ወ ሚን ኸልፊ ወ ዐን የሚኒ ወ ዐን ሺማሊ ወ ሚን ፈውቂ"

private fun longDua(dua: Dua): Dua = dua.copy(
    arabic = LONG_ARABIC,
    amharic = LONG_AMHARIC,
    transliteration = LONG_TRANSLITERATION,
)

/** The same book, every du'a replaced with the long text above. */
private val sampleLongBook: DuaBook = DuaBook(
    categories = sampleBook.categories,
    chapters = sampleBook.chapters.map { chapter ->
        chapter.copy(duas = chapter.duas.map(::longDua))
    },
)

/** Wraps a preview in the real theme, forced light or dark. */
@Composable
private fun GlassPreviewContent(dark: Boolean, content: @Composable () -> Unit) {
    HisnulMuslimTheme(darkTheme = dark) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
        ) {
            content()
        }
    }
}

// --- Screen bodies -----------------------------------------------------------
// One body per screen, with sample data and no theme of its own. Every preview
// below — light, dark and large text — renders one of these, so a screen's
// sample arguments exist in exactly one place.

@Composable
internal fun HomeGlassBody(
    book: DuaBook = sampleBook,
    duaOfTheDay: Dua = book.allDuas.first(),
    initialScrollIndex: Int = 0,
) {
    HomeScreen(
        book = book,
        settings = sampleSettings,
        duaOfTheDay = duaOfTheDay,
        onOpenChapter = {},
        onOpenCategory = {},
        onToggleFavorite = {},
        onCount = {},
        onResetCount = {},
        onOpenFavorites = {},
        onOpenSettings = {},
        onOpenTasbih = {},
        // The session row carries today's ticks, like the app.
        azkarChapter = azkarPreviewChapter,
        onOpenAzkar = {},
        onOpenSearch = {},
        initialScrollIndex = initialScrollIndex,
    )
}

@Composable
internal fun DuaCardGlassBody(dua: Dua = sampleBook.allDuas.first()) {
    DuaCard(
        dua = dua,
        settings = sampleSettings,
        isFavorite = true,
        count = 2,
        onToggleFavorite = {},
        onCount = {},
        onResetCount = {},
        modifier = Modifier.padding(16.dp),
        showChapter = true,
    )
}

@Composable
internal fun SettingsGlassBody(settings: AppSettings = sampleSettings) {
    SettingsScreen(
        settings = settings,
        versionName = "1.2.0",
        onBack = {},
        onThemeMode = {},
        onArabicSize = {},
        onAmharicSize = {},
        onShowArabic = {},
        onShowTranslation = {},
        onShowTransliteration = {},
        onResetCounters = {},
        onClearFavorites = {},
        onOpenAbout = {},
    )
}

@Composable
internal fun TasbihGlassBody() {
    TasbihScreen(
        count = 12,
        onCount = {},
        onReset = {},
        onBack = {},
    )
}

@Composable
internal fun CategoryGlassBody(initialScrollIndex: Int = 0) {
    CategoryScreen(
        book = sampleBook,
        category = sampleBook.categories.first(),
        onBack = {},
        onOpenChapter = {},
        initialScrollIndex = initialScrollIndex,
    )
}

@Composable
internal fun ChapterGlassBody(
    book: DuaBook = sampleBook,
    chapter: Chapter = book.chapters.first(),
    initialScrollIndex: Int = 0,
) {
    ChapterScreen(
        book = book,
        chapter = chapter,
        settings = sampleSettings,
        onBack = {},
        onOpenChapter = {},
        onToggleFavorite = {},
        onCount = {},
        onResetCount = {},
        initialScrollIndex = initialScrollIndex,
    )
}

@Composable
internal fun FavoritesGlassBody(
    book: DuaBook = sampleBook,
    settings: AppSettings = sampleFavorites,
    initialScrollIndex: Int = 0,
) {
    FavoritesScreen(
        book = book,
        settings = settings,
        onBack = {},
        onToggleFavorite = {},
        onCount = {},
        onResetCount = {},
        initialScrollIndex = initialScrollIndex,
    )
}

@Composable
internal fun FavoritesEmptyGlassBody() {
    FavoritesScreen(
        book = sampleBook,
        settings = emptySettings,
        onBack = {},
        onToggleFavorite = {},
        onCount = {},
        onResetCount = {},
    )
}

@Composable
internal fun AboutGlassBody() {
    AboutScreen(appVersion = "1.2.0", onBack = {})
}

// --- Previews ----------------------------------------------------------------
// Group "glass" is one screen in both themes. Group "glass-large-text" repeats
// the same bodies at Android's two common accessibility text steps (1.3× and
// 2.0×): Amharic (Ethiopic) glyphs are much taller than Latin at the same sp,
// so those exist to show whether the hero, the glass cards and the chapter rows
// clip, ellipsize or overlap. The large-text previews are light only because
// font scale changes text metrics, not theme colours.

@Preview(name = "Home – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeGlassLightPreview() {
    GlassPreviewContent(dark = false) { HomeGlassBody() }
}

@Preview(
    name = "Home – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun HomeGlassDarkPreview() {
    GlassPreviewContent(dark = true) { HomeGlassBody() }
}

@Preview(name = "Dua card – light", group = "glass", showBackground = true, widthDp = 400)
@Composable
private fun DuaCardGlassLightPreview() {
    GlassPreviewContent(dark = false) { DuaCardGlassBody() }
}

@Preview(
    name = "Dua card – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun DuaCardGlassDarkPreview() {
    GlassPreviewContent(dark = true) { DuaCardGlassBody() }
}

@Preview(name = "Settings – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 1100)
@Composable
private fun SettingsGlassLightPreview() {
    GlassPreviewContent(dark = false) { SettingsGlassBody() }
}

@Preview(
    name = "Settings – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 1100,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun SettingsGlassDarkPreview() {
    // The dark theme also selects the dark option in the theme row.
    GlassPreviewContent(dark = true) {
        SettingsGlassBody(sampleSettings.copy(themeMode = AppSettings.THEME_DARK))
    }
}

@Preview(name = "Tasbih – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun TasbihGlassLightPreview() {
    GlassPreviewContent(dark = false) { TasbihGlassBody() }
}

@Preview(
    name = "Tasbih – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun TasbihGlassDarkPreview() {
    GlassPreviewContent(dark = true) { TasbihGlassBody() }
}

@Preview(name = "Category – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun CategoryGlassLightPreview() {
    GlassPreviewContent(dark = false) { CategoryGlassBody() }
}

@Preview(
    name = "Category – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun CategoryGlassDarkPreview() {
    GlassPreviewContent(dark = true) { CategoryGlassBody() }
}

@Preview(name = "Chapter – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ChapterGlassLightPreview() {
    GlassPreviewContent(dark = false) { ChapterGlassBody() }
}

@Preview(
    name = "Chapter – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun ChapterGlassDarkPreview() {
    GlassPreviewContent(dark = true) { ChapterGlassBody() }
}

@Preview(name = "Favourites – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun FavoritesGlassLightPreview() {
    GlassPreviewContent(dark = false) { FavoritesGlassBody() }
}

@Preview(
    name = "Favourites – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun FavoritesGlassDarkPreview() {
    GlassPreviewContent(dark = true) { FavoritesGlassBody() }
}

@Preview(name = "Favourites – empty · light", group = "glass", showBackground = true, widthDp = 400, heightDp = 700)
@Composable
private fun FavoritesEmptyGlassLightPreview() {
    GlassPreviewContent(dark = false) { FavoritesEmptyGlassBody() }
}

@Preview(
    name = "Favourites – empty · dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 700,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun FavoritesEmptyGlassDarkPreview() {
    GlassPreviewContent(dark = true) { FavoritesEmptyGlassBody() }
}

@Preview(name = "About – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 1000)
@Composable
private fun AboutGlassLightPreview() {
    GlassPreviewContent(dark = false) { AboutGlassBody() }
}

@Preview(
    name = "About – dark",
    group = "glass",
    showBackground = true,
    widthDp = 400,
    heightDp = 1000,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun AboutGlassDarkPreview() {
    GlassPreviewContent(dark = true) { AboutGlassBody() }
}

// --- Large text previews -----------------------------------------------------

@Preview(
    name = "Home – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1300,
    fontScale = 1.3f,
)
@Composable
private fun HomeGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { HomeGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Home – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1600,
    fontScale = 2.0f,
)
@Composable
private fun HomeGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { HomeGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Category – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1300,
    fontScale = 1.3f,
)
@Composable
private fun CategoryGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { CategoryGlassBody() }
}

@Preview(
    name = "Category – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1600,
    fontScale = 2.0f,
)
@Composable
private fun CategoryGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { CategoryGlassBody() }
}

@Preview(
    name = "Chapter – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1300,
    fontScale = 1.3f,
)
@Composable
private fun ChapterGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { ChapterGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Chapter – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1600,
    fontScale = 2.0f,
)
@Composable
private fun ChapterGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { ChapterGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Settings – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1500,
    fontScale = 1.3f,
)
@Composable
private fun SettingsGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { SettingsGlassBody() }
}

@Preview(
    name = "Settings – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1900,
    fontScale = 2.0f,
)
@Composable
private fun SettingsGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { SettingsGlassBody() }
}

@Preview(
    name = "Tasbih – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1000,
    fontScale = 1.3f,
)
@Composable
private fun TasbihGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { TasbihGlassBody() }
}

@Preview(
    name = "Tasbih – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1200,
    fontScale = 2.0f,
)
@Composable
private fun TasbihGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { TasbihGlassBody() }
}

@Preview(
    name = "Favourites – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1400,
    fontScale = 1.3f,
)
@Composable
private fun FavoritesGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { FavoritesGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Favourites – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1800,
    fontScale = 2.0f,
)
@Composable
private fun FavoritesGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { FavoritesGlassBody(book = sampleLongBook) }
}

@Preview(
    name = "Favourites – empty · large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    fontScale = 1.3f,
)
@Composable
private fun FavoritesEmptyGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { FavoritesEmptyGlassBody() }
}

@Preview(
    name = "Favourites – empty · large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1200,
    fontScale = 2.0f,
)
@Composable
private fun FavoritesEmptyGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { FavoritesEmptyGlassBody() }
}

@Preview(
    name = "About – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1500,
    fontScale = 1.3f,
)
@Composable
private fun AboutGlassLargeText13Preview() {
    GlassPreviewContent(dark = false) { AboutGlassBody() }
}

@Preview(
    name = "About – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 2000,
    fontScale = 2.0f,
)
@Composable
private fun AboutGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) { AboutGlassBody() }
}

@Preview(
    name = "Dua card – large text 1.3×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 700,
    fontScale = 1.3f,
)
@Composable
private fun DuaCardGlassLargeText13Preview() {
    // The long sample, so the card is judged on its own wrapping rather than
    // only inside the chapter and favourites lists.
    GlassPreviewContent(dark = false) {
        DuaCardGlassBody(dua = sampleLongBook.allDuas.first())
    }
}

@Preview(
    name = "Dua card – large text 2.0×",
    group = "glass-large-text",
    showBackground = true,
    widthDp = 400,
    heightDp = 1000,
    fontScale = 2.0f,
)
@Composable
private fun DuaCardGlassLargeText20Preview() {
    GlassPreviewContent(dark = false) {
        DuaCardGlassBody(dua = sampleLongBook.allDuas.first())
    }
}

// --- State previews ----------------------------------------------------------
// The scroll position and the search field are runtime state, so these use the
// seam HomeScreen exposes for previews (initialScrollIndex / initialQuery)
// rather than a mock. Group "glass-states": each pair is the same state in
// both themes.

@Preview(name = "Home – scrolled, frozen header · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeGlassScrolledLightPreview() {
    GlassPreviewContent(dark = false) { HomeGlassBody(initialScrollIndex = 7) }
}

@Preview(
    name = "Home – scrolled, frozen header · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun HomeGlassScrolledDarkPreview() {
    GlassPreviewContent(dark = true) { HomeGlassBody(initialScrollIndex = 7) }
}

@Preview(name = "Home – search results · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeGlassSearchResultsLightPreview() {
    GlassPreviewContent(dark = false) { HomeGlassBody() }
}

@Preview(
    name = "Home – search results · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun HomeGlassSearchResultsDarkPreview() {
    GlassPreviewContent(dark = true) { HomeGlassBody() }
}

@Preview(name = "Home – no results · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 700)
@Composable
private fun HomeGlassNoResultsLightPreview() {
    GlassPreviewContent(dark = false) { HomeGlassBody() }
}

@Preview(
    name = "Home – no results · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 700,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun HomeGlassNoResultsDarkPreview() {
    GlassPreviewContent(dark = true) { HomeGlassBody() }
}

@Preview(name = "Category – scrolled, frozen header · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun CategoryGlassScrolledLightPreview() {
    GlassPreviewContent(dark = false) { CategoryGlassBody(initialScrollIndex = 4) }
}

@Preview(
    name = "Category – scrolled, frozen header · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun CategoryGlassScrolledDarkPreview() {
    GlassPreviewContent(dark = true) { CategoryGlassBody(initialScrollIndex = 4) }
}

@Preview(name = "Chapter – scrolled, frozen header · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ChapterGlassScrolledLightPreview() {
    GlassPreviewContent(dark = false) { ChapterGlassBody(initialScrollIndex = 2) }
}

@Preview(
    name = "Chapter – scrolled, frozen header · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun ChapterGlassScrolledDarkPreview() {
    GlassPreviewContent(dark = true) { ChapterGlassBody(initialScrollIndex = 2) }
}

@Preview(name = "Favourites – scrolled, frozen header · light", group = "glass-states", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun FavoritesGlassScrolledLightPreview() {
    GlassPreviewContent(dark = false) { FavoritesGlassBody(initialScrollIndex = 3) }
}

@Preview(
    name = "Favourites – scrolled, frozen header · dark",
    group = "glass-states",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun FavoritesGlassScrolledDarkPreview() {
    GlassPreviewContent(dark = true) { FavoritesGlassBody(initialScrollIndex = 3) }
}

// --- Sheets ----------------------------------------------------------------
// Rendered as they sit when fully open: the pane at 92% of the screen, its top
// corners rounded, with the page it covers left out on purpose.

@Composable
internal fun SearchSheetGlassBody(query: String = "አላህ") {
    Box(Modifier.fillMaxSize()) {
        DuaSheetFrame(
            title = stringResource(R.string.search),
            onClose = {},
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .align(Alignment.BottomCenter),
        ) {
            SearchSheetBody(
                book = sampleBook,
                settings = sampleFavorites,
                onToggleFavorite = {},
                onCount = {},
                onResetCount = {},
                initialQuery = query,
            )
        }
    }
}

@Composable
internal fun FavoritesSheetGlassBody() {
    Box(Modifier.fillMaxSize()) {
        DuaSheetFrame(
            title = stringResource(R.string.favorites),
            onClose = {},
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .align(Alignment.BottomCenter),
        ) {
            FavoritesSheetBody(
                book = sampleBook,
                settings = sampleFavorites,
                onToggleFavorite = {},
                onCount = {},
                onResetCount = {},
            )
        }
    }
}

@Preview(name = "Search sheet – light", group = "glass-sheets", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun SearchSheetGlassLightPreview() {
    GlassPreviewContent(dark = false) { SearchSheetGlassBody() }
}

@Preview(
    name = "Search sheet – dark",
    group = "glass-sheets",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun SearchSheetGlassDarkPreview() {
    GlassPreviewContent(dark = true) { SearchSheetGlassBody() }
}

@Preview(name = "Favourites sheet – light", group = "glass-sheets", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun FavoritesSheetGlassLightPreview() {
    GlassPreviewContent(dark = false) { FavoritesSheetGlassBody() }
}

@Preview(
    name = "Favourites sheet – dark",
    group = "glass-sheets",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun FavoritesSheetGlassDarkPreview() {
    GlassPreviewContent(dark = true) { FavoritesSheetGlassBody() }
}

// --- Azkar session ---------------------------------------------------------
// Four duas of one chapter with the repeats the book prints (100, 10, 1, 3),
// and a session part-way through: one finished, one started, two untouched.

private val azkarPreviewChapter = Chapter(
    id = 27,
    title = "የጠዋትና የማታ ዚክር",
    categoryId = SAMPLE_DAILY,
    order = 0,
    duas = listOf(
        sampleDua(91, 27, "የጠዋትና የማታ ዚክር", SAMPLE_DAILY, repeat = 100),
        sampleDua(92, 27, "የጠዋትና የማታ ዚክር", SAMPLE_DAILY, repeat = 10),
        sampleDua(75, 27, "የጠዋትና የማታ ዚክር", SAMPLE_DAILY),
        sampleDua(76, 27, "የጠዋትና የማታ ዚክር", SAMPLE_DAILY, repeat = 3),
    ),
)

@Composable
internal fun AzkarGlassBody(counts: Map<Int, Int> = mapOf(92 to 10, 76 to 1)) {
    AzkarScreen(
        chapter = azkarPreviewChapter,
        settings = sampleSettings.copy(azkarCounts = counts),
        onIncrement = { _, _ -> },
        onResetDua = {},
        onResetSession = {},
        onBack = {},
    )
}

@Preview(name = "Azkar – light", group = "glass-azkar", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun AzkarGlassLightPreview() {
    GlassPreviewContent(dark = false) { AzkarGlassBody() }
}

@Preview(
    name = "Azkar – dark",
    group = "glass-azkar",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun AzkarGlassDarkPreview() {
    GlassPreviewContent(dark = true) { AzkarGlassBody() }
}

// --- RTL --------------------------------------------------------------------
// The chrome mirrors when the layout direction does: back chevrons, the header
// actions, the resume panel, the bottom strip. Arabic itself is already Rtl at
// the text level, so these previews check the *screen*, not the ayah.

@Composable
private fun Rtl(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        content()
    }
}

@Composable
internal fun HomeGlassRtlBody() = Rtl { HomeGlassBody() }

@Composable
internal fun ChapterGlassRtlBody() = Rtl { ChapterGlassBody() }

@Composable
internal fun SearchSheetGlassRtlBody() = Rtl { SearchSheetGlassBody() }

@Preview(name = "Home – RTL", group = "glass-rtl", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeGlassRtlPreview() {
    GlassPreviewContent(dark = false) { HomeGlassRtlBody() }
}

@Preview(name = "Reader – RTL", group = "glass-rtl", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ChapterGlassRtlPreview() {
    GlassPreviewContent(dark = false) { ChapterGlassRtlBody() }
}

@Preview(name = "Search sheet – RTL", group = "glass-rtl", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun SearchSheetRtlPreview() {
    GlassPreviewContent(dark = false) { SearchSheetGlassRtlBody() }
}

// --- Display settings sheet -------------------------------------------------

@Composable
internal fun DisplaySheetGlassBody(settings: AppSettings = sampleSettings) {
    Box(Modifier.fillMaxSize()) {
        DuaSheetFrame(
            title = stringResource(R.string.display_settings),
            onClose = {},
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .align(Alignment.BottomCenter),
        ) {
            DisplaySheetBody(
                settings = settings,
                sample = sampleBook.allDuas.first(),
                onArabicSize = {},
                onAmharicSize = {},
                onToggleTransliteration = {},
                onToggleTranslation = {},
            )
        }
    }
}

@Preview(name = "Display sheet – light", group = "glass-sheets", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun DisplaySheetGlassLightPreview() {
    GlassPreviewContent(dark = false) { DisplaySheetGlassBody() }
}

@Preview(
    name = "Display sheet – dark",
    group = "glass-sheets",
    showBackground = true,
    widthDp = 400,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    backgroundColor = 0xFF0B1310,
)
@Composable
private fun DisplaySheetGlassDarkPreview() {
    GlassPreviewContent(dark = true) { DisplaySheetGlassBody() }
}
