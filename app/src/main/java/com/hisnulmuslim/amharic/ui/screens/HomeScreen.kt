package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.CategoryCard
import com.hisnulmuslim.amharic.ui.components.ChapterRow
import com.hisnulmuslim.amharic.ui.components.ChapterTransition
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.EmptyState
import com.hisnulmuslim.amharic.ui.components.EntranceGate
import com.hisnulmuslim.amharic.ui.components.HeaderIcon
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.glassBackdrop
import com.hisnulmuslim.amharic.ui.components.glassEdge
import com.hisnulmuslim.amharic.ui.components.isLightTheme
import com.hisnulmuslim.amharic.ui.components.pressable
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import com.hisnulmuslim.amharic.ui.components.sheenSweep
import com.hisnulmuslim.amharic.ui.theme.GoldBright
import com.hisnulmuslim.amharic.ui.theme.GoldHairline
import com.hisnulmuslim.amharic.ui.theme.arabicTextStyle
import com.hisnulmuslim.amharic.ui.theme.categoryAccent
import com.hisnulmuslim.amharic.ui.theme.heroContent
import com.hisnulmuslim.amharic.ui.theme.heroGradient

@OptIn(ExperimentalMaterial3Api::class)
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
    /** The adhkar chapter, shown as a session row. Null hides the row. */
    azkarChapter: Chapter? = null,
    onOpenAzkar: () -> Unit = {},
    // Seeds for previews, which cannot scroll or type: they open the screen on a
    // search result set or part-way down the list so those states can be seen.
    initialQuery: String = "",
    initialScrollIndex: Int = 0,
    /** Links the chapter rows to the reader. Null outside navigation. */
    transition: ChapterTransition? = null,
    // Held by the navigation host, so coming back from a chapter does not
    // replay every entrance underneath the shared-element morph.
    entranceGate: EntranceGate = rememberEntranceGate(),
) {
    val sidePadding = contentSidePadding()
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6 } }

    val results = remember(query) { book.search(query) }
    val grouped = remember(book) {
        book.categories
            .map { category -> category to book.chaptersOf(category.id) }
            .filter { (_, chapters) -> chapters.isNotEmpty() }
    }
    val accentIndex = remember(book) {
        book.categories.mapIndexed { index, category -> category.id to index }.toMap()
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
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                icon = { Icon(Icons.Filled.Timer, contentDescription = null) },
                text = { Text(stringResource(R.string.tasbih)) },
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
                bottom = innerPadding.calculateBottomPadding() + 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "search") {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    modifier = Modifier.entrance(
                        gate = entranceGate,
                        key = "search",
                        delayMillis = 40,
                        distance = 22f,
                    ),
                )
            }

            if (query.isBlank()) {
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
                        DuaOfTheDayCard(
                            dua = duaOfTheDay,
                            book = book,
                            entranceGate = entranceGate,
                            isFavorite = settings.favorites.contains(duaOfTheDay.id),
                            onClick = { onOpenChapter(duaOfTheDay.chapterId) },
                            onToggleFavorite = { onToggleFavorite(duaOfTheDay.id) },
                        )
                    }
                }

                item(key = "categories-title") {
                    SectionHeader(
                        title = stringResource(R.string.categories),
                        trailing = stringResource(R.string.categories_count, book.categories.size),
                        modifier = Modifier
                            .padding(top = 4.dp)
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
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item(key = "chapters-title") {
                    SectionHeader(
                        title = stringResource(R.string.all_chapters),
                        trailing = stringResource(
                            R.string.chapters_count,
                            book.chapters.size,
                            book.allDuas.size,
                        ),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                grouped.forEach { (category, chapters) ->
                    item(key = "group-${category.id}") {
                        ChapterGroup(
                            category = category,
                            chapters = chapters,
                            accentIndex = accentIndex[category.id] ?: 0,
                            onOpenChapter = onOpenChapter,
                            transition = transition,
                        )
                    }
                }
            } else {
                item(key = "results-title") {
                    SectionHeader(
                        title = stringResource(R.string.search_results),
                        trailing = stringResource(R.string.duas_count, results.size),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (results.isEmpty()) {
                    item(key = "no-results") {
                        EmptyState(
                            title = stringResource(R.string.no_results),
                            hint = stringResource(R.string.no_results_hint),
                            icon = Icons.Filled.Search,
                        )
                    }
                } else {
                    items(items = results, key = { dua: Dua -> "result-${dua.id}" }) { dua ->
                        DuaCard(
                            dua = dua,
                            settings = settings,
                            isFavorite = settings.favorites.contains(dua.id),
                            count = settings.counters[dua.id] ?: 0,
                            onToggleFavorite = { onToggleFavorite(dua.id) },
                            onCount = { onCount(dua) },
                            onResetCount = { onResetCount(dua.id) },
                            showChapter = true,
                            // Matches glide to their new place as the query
                            // narrows, instead of snapping between sets.
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(20.dp)),
    ) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = stringResource(R.string.search_hint),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = stringResource(R.string.clear_search),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = MaterialTheme.colorScheme.primary,
        ),
    )
    }
}

/** A category heading followed by one card holding all of its chapters. */
@Composable
private fun ChapterGroup(
    category: Category,
    chapters: List<Chapter>,
    accentIndex: Int,
    onOpenChapter: (Int) -> Unit,
    transition: ChapterTransition? = null,
) {
    val light = isLightTheme()
    val (accent, _) = categoryAccent(accentIndex, light)
    Column {
        SectionHeader(
            title = category.title,
            trailing = stringResource(
                R.string.chapters_count,
                chapters.size,
                chapters.sumOf { it.duas.size },
            ),
            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(24.dp)),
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
                            modifier = Modifier.padding(start = 70.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaOfTheDayCard(
    dua: Dua,
    book: DuaBook,
    entranceGate: EntranceGate,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val light = isLightTheme()
    val content = heroContent(light)
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(
                gate = entranceGate,
                key = "daily",
                delayMillis = 80,
                distance = 30f,
            )
            .background(Brush.linearGradient(heroGradient(light)))
            .glassEdge(shape)
            .sheenSweep(gate = entranceGate, key = "daily-sheen", delayMillis = 520)
            .pressable(interaction, scale = 0.985f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        // Faint concentric rings, a quiet nod to the geometric ornament.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 46.dp, y = (-46).dp)
                .size(152.dp)
                .border(1.dp, GoldHairline, CircleShape),
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 24.dp, y = (-24).dp)
                .size(96.dp)
                .border(1.dp, GoldHairline.copy(alpha = 0.5f), CircleShape),
        )
        // Gold hairline along the top edge.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, GoldHairline, Color.Transparent),
                    ),
                ),
        )

        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(content.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Spacer(Modifier.width(9.dp))
                Text(
                    text = stringResource(R.string.dua_of_the_day),
                    style = MaterialTheme.typography.labelLarge,
                    color = content,
                )
                Spacer(Modifier.weight(1f))
                HeroFavorite(
                    isFavorite = isFavorite,
                    content = content,
                    onToggle = onToggleFavorite,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = dua.chapterTitle,
                style = MaterialTheme.typography.titleMedium,
                color = content.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (dua.arabic.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = dua.arabic,
                    style = arabicTextStyle(20f),
                    color = content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = dua.amharic,
                style = MaterialTheme.typography.bodyMedium,
                color = content.copy(alpha = 0.92f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroPill("${book.chapters.size} ምዕራፍ", content)
                HeroPill("${book.allDuas.size} ዱዓ", content)
                HeroPill("${book.categories.size} ምድብ", content)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ንበብ",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroFavorite(
    isFavorite: Boolean,
    content: Color,
    onToggle: () -> Unit,
) {
    val pop = remember { Animatable(1f) }
    var initialised by remember { mutableStateOf(false) }
    LaunchedEffect(isFavorite) {
        if (initialised) {
            pop.snapTo(0.7f)
            pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
        }
        initialised = true
    }
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f)),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = stringResource(
                if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
            ),
            tint = content.copy(alpha = if (isFavorite) 1f else 0.7f),
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                },
        )
    }
}

@Composable
private fun HeroPill(text: String, content: Color) {
    Surface(
        shape = CircleShape,
        color = content.copy(alpha = 0.14f),
        contentColor = content,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
