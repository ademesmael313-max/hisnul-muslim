package com.hisnulmuslim.amharic.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.DuaCard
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

private val sampleSettings = AppSettings(
    arabicSize = 24f,
    amharicSize = 16f,
    favorites = setOf(1),
    counters = mapOf(1 to 2),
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

// --- Home --------------------------------------------------------------------

@Preview(name = "Home – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun HomeGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        HomeScreen(
            book = sampleBook,
            settings = sampleSettings,
            duaOfTheDay = sampleBook.allDuas.first(),
            onOpenChapter = {},
            onOpenCategory = {},
            onToggleFavorite = {},
            onCount = {},
            onResetCount = {},
            onOpenFavorites = {},
            onOpenSettings = {},
            onOpenTasbih = {},
        )
    }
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
    GlassPreviewContent(dark = true) {
        HomeScreen(
            book = sampleBook,
            settings = sampleSettings,
            duaOfTheDay = sampleBook.allDuas.first(),
            onOpenChapter = {},
            onOpenCategory = {},
            onToggleFavorite = {},
            onCount = {},
            onResetCount = {},
            onOpenFavorites = {},
            onOpenSettings = {},
            onOpenTasbih = {},
        )
    }
}

// --- Dua card ----------------------------------------------------------------

@Preview(name = "Dua card – light", group = "glass", showBackground = true, widthDp = 400)
@Composable
private fun DuaCardGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        DuaCard(
            dua = sampleBook.allDuas.first(),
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
    GlassPreviewContent(dark = true) {
        DuaCard(
            dua = sampleBook.allDuas.first(),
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
}

// --- Settings ----------------------------------------------------------------

@Preview(name = "Settings – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 1100)
@Composable
private fun SettingsGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        SettingsScreen(
            settings = sampleSettings,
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
    GlassPreviewContent(dark = true) {
        SettingsScreen(
            settings = sampleSettings.copy(themeMode = AppSettings.THEME_DARK),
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
}

// --- Tasbih ------------------------------------------------------------------

@Preview(name = "Tasbih – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun TasbihGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        TasbihScreen(
            count = 12,
            onCount = {},
            onReset = {},
            onBack = {},
        )
    }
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
    GlassPreviewContent(dark = true) {
        TasbihScreen(
            count = 12,
            onCount = {},
            onReset = {},
            onBack = {},
        )
    }
}

// --- Category ----------------------------------------------------------------

@Preview(name = "Category – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun CategoryGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        CategoryScreen(
            book = sampleBook,
            category = sampleBook.categories.first(),
            onBack = {},
            onOpenChapter = {},
        )
    }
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
    GlassPreviewContent(dark = true) {
        CategoryScreen(
            book = sampleBook,
            category = sampleBook.categories.first(),
            onBack = {},
            onOpenChapter = {},
        )
    }
}

// --- Chapter reader ----------------------------------------------------------

@Preview(name = "Chapter – light", group = "glass", showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ChapterGlassLightPreview() {
    GlassPreviewContent(dark = false) {
        ChapterScreen(
            book = sampleBook,
            chapter = sampleBook.chapters.first(),
            settings = sampleSettings,
            onBack = {},
            onOpenChapter = {},
            onToggleFavorite = {},
            onCount = {},
            onResetCount = {},
        )
    }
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
    GlassPreviewContent(dark = true) {
        ChapterScreen(
            book = sampleBook,
            chapter = sampleBook.chapters.first(),
            settings = sampleSettings,
            onBack = {},
            onOpenChapter = {},
            onToggleFavorite = {},
            onCount = {},
            onResetCount = {},
        )
    }
}
