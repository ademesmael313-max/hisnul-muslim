package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.ChapterRow
import com.hisnulmuslim.amharic.ui.components.ChapterTransition
import com.hisnulmuslim.amharic.ui.components.EmptyState
import com.hisnulmuslim.amharic.ui.components.EntranceGate
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.components.categoryIcon
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.glassBackdrop
import com.hisnulmuslim.amharic.ui.components.glassEdge
import com.hisnulmuslim.amharic.ui.components.isLightTheme
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import com.hisnulmuslim.amharic.ui.components.sheenSweep
import com.hisnulmuslim.amharic.ui.theme.HisnulMuslimTheme
import com.hisnulmuslim.amharic.ui.theme.categoryAccent

/** All chapters of one category, with a hero card and the chapter list. */
@Composable
fun CategoryScreen(
    book: DuaBook,
    category: Category,
    onBack: () -> Unit,
    onOpenChapter: (Int) -> Unit,
    // Preview seed: opens the screen part-way down so the frozen header shows.
    initialScrollIndex: Int = 0,
    /** Links the chapter rows to the reader. Null outside navigation. */
    transition: ChapterTransition? = null,
    // Held by the navigation host, so coming back from a chapter does not
    // replay the hero entrance underneath the shared-element morph.
    entranceGate: EntranceGate = rememberEntranceGate(),
) {
    val sidePadding = contentSidePadding()
    val chapters = book.chaptersOf(category.id)
    val duas = chapters.sumOf { it.duas.size }
    val light = isLightTheme()
    val accentIndex = book.categories.indexOfFirst { it.id == category.id }.coerceAtLeast(0)
    val (accent, container) = categoryAccent(accentIndex, light)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6 } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = category.title,
                kicker = stringResource(R.string.categories),
                onBack = onBack,
                frosted = scrolled,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .glassBackdrop(),
            state = listState,
            contentPadding = PaddingValues(
                start = sidePadding,
                end = sidePadding,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                CategoryHero(
                    category = category,
                    entranceGate = entranceGate,
                    accent = accent,
                    container = container,
                    chapters = chapters.size,
                    duas = duas,
                    light = light,
                )
            }

            if (chapters.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.category_empty),
                        hint = stringResource(R.string.category_empty_hint),
                    )
                }
            } else {
                item(key = "chapters-title") {
                    SectionHeader(
                        title = stringResource(R.string.all_chapters),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                item(key = "chapters") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glass(RoundedCornerShape(24.dp)),
                    ) {
                        Column(Modifier.padding(vertical = 4.dp)) {
                            chapters.forEachIndexed { index, chapter: Chapter ->
                                ChapterRow(
                                    chapter = chapter,
                                    categoryTitle = category.title,
                                    onClick = { onOpenChapter(chapter.id) },
                                    accent = accent,
                                    transition = transition,
                                )
                                if (index != chapters.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 70.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryHero(
    category: Category,
    entranceGate: EntranceGate,
    accent: Color,
    container: Color,
    chapters: Int,
    duas: Int,
    light: Boolean,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(
                gate = entranceGate,
                key = "hero",
                delayMillis = 40,
                distance = 26f,
            )
            .background(Brush.linearGradient(listOf(container, container.copy(alpha = 0.55f))))
            .glassEdge(shape)
            .sheenSweep(gate = entranceGate, key = "hero-sheen", delayMillis = 460),
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-40).dp)
                .size(140.dp)
                .border(1.dp, accent.copy(alpha = 0.16f), CircleShape),
        )
        Column(Modifier.padding(22.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(accent, accent.copy(alpha = 0.72f)),
                        ),
                        RoundedCornerShape(18.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = categoryIcon(category.icon),
                    contentDescription = null,
                    tint = if (light) Color.White else Color(0xFF08150F),
                    modifier = Modifier.size(27.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.chapters_count, chapters, duas),
                style = MaterialTheme.typography.labelLarge,
                color = accent,
            )
            if (category.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

// --- Previews ---------------------------------------------------------------
// Sample data keeps the previews independent of the bundled JSON asset.

private const val PREVIEW_CATEGORY_ID = "preview_purity"

private fun previewBook(category: Category, chapters: List<Chapter>): DuaBook =
    DuaBook(categories = listOf(category), chapters = chapters)

private fun previewChapters(categoryId: String, titles: List<String>): List<Chapter> =
    titles.mapIndexed { index, title ->
        val id = index + 1
        Chapter(
            id = id,
            title = title,
            categoryId = categoryId,
            order = index,
            duas = listOf(
                Dua(
                    id = id,
                    arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                    amharic = "አላህ ጥራት ይገባው፤ ምስጋናም ለእሱ ነው።",
                    repeat = 1,
                    chapterId = id,
                    chapterTitle = title,
                    categoryId = categoryId,
                ),
            ),
        )
    }

@Preview(name = "Category", showBackground = true)
@Composable
private fun CategoryScreenPreview() {
    val category = Category(
        id = PREVIEW_CATEGORY_ID,
        title = "ንጽሕናና ልብስ",
        description = "ከመታጠብ፣ ከውዱእና ከልብስ ጋር የተያያዙ ዱዓዎች።",
        icon = "Opacity",
    )
    HisnulMuslimTheme {
        CategoryScreen(
            book = previewBook(
                category,
                previewChapters(
                    category.id,
                    listOf("ልብስ ሲለብስ", "አዲስ ልብስ ሲለብስ", "ውዱእ ከመጀመሩ በፊት"),
                ),
            ),
            category = category,
            onBack = {},
            onOpenChapter = {},
        )
    }
}

@Preview(name = "Category – long title", showBackground = true)
@Composable
private fun CategoryScreenLongTitlePreview() {
    val category = Category(
        id = PREVIEW_CATEGORY_ID,
        title = "ረዥም ርዕስ ያላቸው የጉዞ፣ የመንገድና የትራንስፖርት ዱዓዎችና ዚክሮች",
        description = "ይህ ምድብ ርዕሱ በሁለት መስመር ሲቆረጥ እና በላይኛው አሞሌ ሲጨምቀር እንዴት እንደሚታይ ለመመልከት ነው።",
        icon = "Flight",
    )
    HisnulMuslimTheme {
        CategoryScreen(
            book = previewBook(
                category,
                previewChapters(
                    category.id,
                    listOf(
                        "ቤት ሲለቅና ወደ ጉዞ ሲዘጋጅ የሚባል ረዥም ዱዓ",
                        "ተሽከርካሪ ሲሳፈርና ጉዞ ሲጀመር",
                        "ወደ አዲስ ቦታ ሲደርስ",
                    ),
                ),
            ),
            category = category,
            onBack = {},
            onOpenChapter = {},
        )
    }
}

@Preview(name = "Category – empty", showBackground = true)
@Composable
private fun CategoryScreenEmptyPreview() {
    val category = Category(
        id = PREVIEW_CATEGORY_ID,
        title = "ባዶ ምድብ",
        description = "ገና ምዕራፍ ያልተጨመረበት ምድብ።",
        icon = "Bookmark",
    )
    HisnulMuslimTheme {
        CategoryScreen(
            book = previewBook(category, emptyList()),
            category = category,
            onBack = {},
            onOpenChapter = {},
        )
    }
}
