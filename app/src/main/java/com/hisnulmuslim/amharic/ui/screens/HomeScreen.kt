package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.CategoryCard
import com.hisnulmuslim.amharic.ui.components.ChapterRow
import com.hisnulmuslim.amharic.ui.components.ChapterTransition
import com.hisnulmuslim.amharic.ui.components.EntranceGate
import com.hisnulmuslim.amharic.ui.components.HeaderIcon
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.isLightTheme
import com.hisnulmuslim.amharic.ui.components.pressable
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import com.hisnulmuslim.amharic.ui.theme.TabularNumberStyle
import com.hisnulmuslim.amharic.ui.theme.categoryAccent
import com.hisnulmuslim.amharic.ui.theme.heroContent
import com.hisnulmuslim.amharic.ui.theme.heroContentMuted
import com.hisnulmuslim.amharic.ui.theme.heroPanel
import androidx.compose.material3.HorizontalDivider

/**
 * The home screen, as an editorial index: a title, one way to search, one card
 * that remembers where you stopped, then the book — filtered by a row of pills
 * rather than tucked behind nested grids.
 */
@Composable
fun HomeScreen(
    book: DuaBook,
    settings: AppSettings,
    duaOfTheDay: Dua?,
    onOpenChapter: (Int) -> Unit,
    onOpenCategory: (String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenSearch: () -> Unit = {},
    /** The adhkar chapter, shown as a session row. Null hides the row. */
    azkarChapter: Chapter? = null,
    onOpenAzkar: () -> Unit = {},
    // Preview seed: opens the screen part-way down so the tinted header shows.
    initialScrollIndex: Int = 0,
    /** Links the chapter rows to the reader. Null outside navigation. */
    transition: ChapterTransition? = null,
    // Held by the navigation host, so coming back from a chapter does not
    // replay every entrance underneath the shared-element morph.
    entranceGate: EntranceGate = rememberEntranceGate(),
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6
        }
    }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }

    val grouped = remember(book, filter) {
        book.categories
            .map { category -> category to book.chaptersOf(category.id) }
            .filter { (category, chapters) -> chapters.isNotEmpty() && (filter == null || category.id == filter) }
    }
    val accentIndex = remember(book) {
        book.categories.mapIndexed { index, category -> category.id to index }.toMap()
    }
    val resume = remember(book, settings.lastChapterId) {
        book.chapter(settings.lastChapterId)?.let { chapter ->
            chapter to settings.lastChapterIndex.coerceIn(0, chapter.duas.size)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.home_title),
                kicker = stringResource(R.string.home_subtitle),
                frosted = scrolled,
                actions = {
                    HeaderIcon(
                        icon = Icons.Filled.BookmarkBorder,
                        label = stringResource(R.string.favorites),
                        onClick = onOpenFavorites,
                    )
                    Spacer(Modifier.width(8.dp))
                    HeaderIcon(
                        icon = Icons.Filled.Settings,
                        label = stringResource(R.string.settings),
                        onClick = onOpenSettings,
                    )
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenTasbih,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Filled.Timer, contentDescription = null) },
                text = { Text(stringResource(R.string.tasbih)) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "search") {
                SearchPill(
                    onClick = onOpenSearch,
                    modifier = Modifier.entrance(
                        gate = entranceGate,
                        key = "search",
                        delayMillis = 40,
                        distance = 18f,
                    ),
                )
            }

            if (resume != null) {
                item(key = "resume") {
                    ResumeCard(
                        chapter = resume.first,
                        index = resume.second,
                        onResume = { onOpenChapter(resume.first.id) },
                        entranceGate = entranceGate,
                    )
                }
            }

            if (azkarChapter != null) {
                item(key = "azkar") {
                    AzkarEntryCard(
                        chapter = azkarChapter,
                        done = azkarChapter.duas.count { dua ->
                            (settings.azkarCounts[dua.id] ?: 0) >= azkarTarget(dua)
                        },
                        total = azkarChapter.duas.size,
                        onClick = onOpenAzkar,
                        entranceGate = entranceGate,
                    )
                }
            }

            if (duaOfTheDay != null) {
                item(key = "daily") {
                    DailyDuaRow(
                        dua = duaOfTheDay,
                        isFavorite = settings.favorites.contains(duaOfTheDay.id),
                        onClick = { onOpenChapter(duaOfTheDay.chapterId) },
                        onToggleFavorite = { onToggleFavorite(duaOfTheDay.id) },
                        entranceGate = entranceGate,
                    )
                }
            }

            item(key = "filters") {
                CategoryFilterRow(
                    categories = book.categories.map { it.id to it.title },
                    selected = filter,
                    onSelect = { filter = it },
                )
            }

            if (filter == null) {
                item(key = "categories-title") {
                    SectionHeader(
                        title = stringResource(R.string.categories),
                        trailing = stringResource(R.string.categories_count, book.categories.size),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .entrance(
                                gate = entranceGate,
                                key = "categories-title",
                                delayMillis = 120,
                                distance = 18f,
                            ),
                    )
                }
                itemsIndexed(
                    items = book.categories.chunked(2),
                    key = { _, row -> row.joinToString("-") { it.id } },
                ) { _, row ->
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        row.forEach { category ->
                            CategoryCard(
                                category = category,
                                chapterCount = book.chaptersOf(category.id).size,
                                accentIndex = accentIndex[category.id] ?: 0,
                                onClick = { onOpenCategory(category.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (row.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            grouped.forEach { (category, chapters) ->
                item(key = "section-${category.id}") {
                    SectionHeader(
                        title = category.title,
                        trailing = stringResource(R.string.duas_count, chapters.sumOf { it.duas.size }),
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                item(key = "chapters-${category.id}") {
                    ChapterGroup(
                        category = category,
                        chapters = chapters,
                        accent = categoryAccent(accentIndex[category.id] ?: 0, isLightTheme()),
                        onOpenChapter = onOpenChapter,
                        transition = transition,
                    )
                }
            }

            item(key = "footer") {
                Column(Modifier.padding(top = 6.dp, bottom = 4.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "ሂስኑል ሙስሊም · ${book.chapters.size} ምዕራፍ · ${book.allDuas.size} ዱዓ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Semantics handles for the instrumented smoke tests: the two home targets the
 * tests cannot single out by text alone (the pill repeats its hint in the
 * sheet, and the dua of the day shares its chapter title with the index rows).
 */
object HomeTestTags {
    const val SEARCH = "home:search"
    const val DAILY_DUA = "home:dua-of-day"
}

/** The one search affordance: a quiet pill that opens the search sheet. */
@Composable
private fun SearchPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(HomeTestTags.SEARCH)
            .glass(RoundedCornerShape(14.dp))
            .pressable(interaction, scale = 0.99f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.search_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * "Continue reading": the one panel on the page with a filled field. It carries
 * the chapter number, the title, how far into the chapter you are and a resume
 * pill — nothing else.
 */
@Composable
private fun ResumeCard(
    chapter: Chapter,
    index: Int,
    onResume: () -> Unit,
    entranceGate: EntranceGate,
) {
    val light = isLightTheme()
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)
    val fraction = if (chapter.duas.isEmpty()) 0f else (index.toFloat() / chapter.duas.size)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(gate = entranceGate, key = "resume", delayMillis = 80, distance = 24f)
            .clip(shape)
            .background(heroPanel(light))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .pressable(interaction, scale = 0.985f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onResume,
            )
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.continue_reading),
                style = MaterialTheme.typography.labelSmall,
                color = heroContentMuted(light),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "%02d".format(chapter.id),
                style = TabularNumberStyle,
                color = heroContentMuted(light),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = chapter.title,
            style = MaterialTheme.typography.headlineSmall,
            color = heroContent(light),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.duas_count, chapter.duas.size),
                style = MaterialTheme.typography.labelSmall,
                color = heroContentMuted(light),
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.labelLarge,
                    color = heroContent(light),
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = heroContent(light),
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        // Reading progress, as the card's own underlining: a hairline that fills.
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(heroContentMuted(light).copy(alpha = 0.25f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(heroContent(light)),
            )
        }
    }
}

/** Dua of the day, as a line in the index rather than a second hero. */
@Composable
private fun DailyDuaRow(
    dua: Dua,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    entranceGate: EntranceGate,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(gate = entranceGate, key = "daily", delayMillis = 100, distance = 20f)
            .testTag(HomeTestTags.DAILY_DUA)
            .glass(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            // Says what the row is; the chapter title is already in the index.
            Text(
                text = stringResource(R.string.dua_of_the_day),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dua.amharic,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(38.dp)) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = stringResource(
                    if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
                ),
                tint = if (isFavorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

/** A horizontally scrolling row of pills: all, or one category. */
@Composable
private fun CategoryFilterRow(
    categories: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterPill(
            label = stringResource(R.string.filter_all),
            selected = selected == null,
            onClick = { onSelect(null) },
        )
        categories.forEach { (id, title) ->
            FilterPill(
                label = title,
                selected = selected == id,
                onClick = { onSelect(if (selected == id) null else id) },
            )
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .border(
                1.dp,
                if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = content)
    }
}

/** One category's chapters, as a single hairline pane with dividers inside it. */
@Composable
private fun ChapterGroup(
    category: com.hisnulmuslim.amharic.data.Category,
    chapters: List<Chapter>,
    accent: Color,
    onOpenChapter: (Int) -> Unit,
    transition: ChapterTransition?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(18.dp)),
    ) {
        Column(Modifier.padding(vertical = 4.dp)) {
            chapters.forEachIndexed { index, chapter ->
                ChapterRow(
                    chapter = chapter,
                    categoryTitle = category.title,
                    onClick = { onOpenChapter(chapter.id) },
                    accent = accent,
                    transition = transition,
                )
                if (index != chapters.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}
