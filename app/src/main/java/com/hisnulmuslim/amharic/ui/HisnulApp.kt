package com.hisnulmuslim.amharic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hisnulmuslim.amharic.BookUiState
import com.hisnulmuslim.amharic.BookViewModel
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.ChapterTransition
import com.hisnulmuslim.amharic.ui.components.DuaSheet
import com.hisnulmuslim.amharic.ui.components.DuaSheetController
import com.hisnulmuslim.amharic.ui.components.DuaSheetHost
import com.hisnulmuslim.amharic.ui.components.LocalDuaSheetController
import com.hisnulmuslim.amharic.ui.components.ErrorScreen
import com.hisnulmuslim.amharic.ui.components.LoadingScreen
import com.hisnulmuslim.amharic.ui.components.MessageScreen
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import com.hisnulmuslim.amharic.ui.screens.AboutScreen
import com.hisnulmuslim.amharic.ui.screens.CategoryScreen
import com.hisnulmuslim.amharic.ui.screens.ChapterScreen
import com.hisnulmuslim.amharic.ui.screens.FavoritesScreen
import com.hisnulmuslim.amharic.ui.screens.HomeScreen
import com.hisnulmuslim.amharic.ui.screens.AzkarScreen
import com.hisnulmuslim.amharic.ui.screens.SettingsScreen
import com.hisnulmuslim.amharic.ui.screens.TasbihScreen
import com.hisnulmuslim.amharic.ui.sheets.DisplaySheetBody
import com.hisnulmuslim.amharic.ui.sheets.FavoritesSheetBody
import com.hisnulmuslim.amharic.ui.sheets.SearchSheetBody
import com.hisnulmuslim.amharic.ui.theme.HisnulMuslimTheme

/**
 * The adhkar chapter the session screen walks through: "የጠዋትና የማታ ዚክር" (id 27) in the
 * bundled asset. Kept here rather than in the data layer so a re-numbered asset
 * fails loudly at the one place that chooses it.
 */
private const val AZKAR_CHAPTER_ID = 27

private object Routes {
    const val HOME = "home"
    const val CATEGORY = "category/{categoryId}"
    const val CHAPTER = "chapter/{chapterId}"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val TASBIH = "tasbih"
    const val AZKAR = "azkar"

    fun category(id: String) = "category/$id"

    fun chapter(id: Int) = "chapter/$id"
}

@Composable
fun HisnulApp(
    appVersion: String,
    viewModel: BookViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsState()
    val bookState by viewModel.bookState.collectAsState()

    val darkTheme = when (settings.themeMode) {
        AppSettings.THEME_LIGHT -> false
        AppSettings.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    SystemBarIcons(darkTheme = darkTheme)

    HisnulMuslimTheme(darkTheme = darkTheme) {
        when (val state = bookState) {
            is BookUiState.Loading -> LoadingScreen()
            is BookUiState.Failed -> ErrorScreen(onRetry = viewModel::loadBook)
            is BookUiState.Ready -> AppNavigation(
                book = state.book,
                settings = settings,
                appVersion = appVersion,
                viewModel = viewModel,
            )
        }
    }
}

/**
 * Keeps the status and navigation bar icons legible when the in-app theme
 * differs from the system one. `enableEdgeToEdge()` only looks at the system's
 * night mode, so a user who picks the dark theme on a light phone would get
 * dark icons over the dark backdrop (and the other way round).
 */
@Composable
private fun SystemBarIcons(darkTheme: Boolean) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val view = LocalView.current
    SideEffect {
        val window = context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AppNavigation(
    book: DuaBook,
    settings: AppSettings,
    appVersion: String,
    viewModel: BookViewModel,
) {
    val navController = rememberNavController()
    // Entrance gates live above the destinations: coming back from the reader
    // must not replay the list's entrance animations underneath the morph that
    // is flying the card back into place.
    val homeEntrance = rememberEntranceGate()
    val categoryEntrance = rememberEntranceGate()

    // Once a card is morphing, the pages themselves only cross-dissolve: sliding
    // the whole screen as well would drag the card off its own path.
    val calmEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        fadeIn(tween(240))
    }
    val calmExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        fadeOut(tween(200))
    }

    val sheetController = remember { DuaSheetController() }

    CompositionLocalProvider(LocalDuaSheetController provides sheetController) {
        // Sheets are hosted above the navigation graph, so raising one leaves the
        // reader composed underneath and the page can recede behind it.
        DuaSheetHost(
            controller = sheetController,
            sheet = { open ->
                when (open) {
                    DuaSheet.SEARCH -> SearchSheetBody(
                        book = book,
                        settings = settings,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                        onResetCount = viewModel::resetCounter,
                    )

                    DuaSheet.DISPLAY -> DisplaySheetBody(
                        settings = settings,
                        sample = book.allDuas.firstOrNull(),
                        onArabicSize = viewModel::setArabicSize,
                        onAmharicSize = viewModel::setAmharicSize,
                        onToggleTransliteration = viewModel::setShowTransliteration,
                        onToggleTranslation = viewModel::setShowTranslation,
                    )

                    DuaSheet.FAVORITES -> FavoritesSheetBody(
                        book = book,
                        settings = settings,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                        onResetCount = viewModel::resetCounter,
                    )
                }
            },
        ) {
            // The shared-element host: it owns the overlay the morphing card is
            // drawn in, and has to wrap the NavHost so both ends of a transition —
            // the card in the list and the header in the reader — find each other.
            SharedTransitionLayout {
                // NavHost's builder lambdas are not inline, so the SharedTransitionScope
                // receiver does not reach the destinations: hold it and hand it down.
                val shared = this

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = {
                        slideInHorizontally(
                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                        ) { width -> width / 10 } + fadeIn(tween(240))
                    },
                    exitTransition = { fadeOut(tween(160)) },
                    popEnterTransition = { fadeIn(tween(220)) },
                    popExitTransition = {
                        slideOutHorizontally(
                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                        ) { width -> width / 10 } + fadeOut(tween(200))
                    },
                ) {
                    composable(Routes.HOME, popEnterTransition = calmEnter) {
                        HomeScreen(
                            book = book,
                            settings = settings,
                            duaOfTheDay = book.allDuas.firstOrNull { it.id == viewModel.duaOfTheDayId },
                            onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                            onOpenCategory = { navController.navigate(Routes.category(it)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                            onResetCount = viewModel::resetCounter,
                            onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenTasbih = { navController.navigate(Routes.TASBIH) },
                            azkarChapter = book.chapter(AZKAR_CHAPTER_ID),
                            onOpenAzkar = { navController.navigate(Routes.AZKAR) },
                            // Search lives in the sheet, so the home screen only
                            // needs a pill that raises it.
                            onOpenSearch = { sheetController.open(DuaSheet.SEARCH) },
                            // One instance per destination: a fresh object on every
                            // recomposition would churn every card's parameters.
                            transition = remember(shared) { ChapterTransition(shared, this) },
                            entranceGate = homeEntrance,
                        )
                    }

                    composable(
                        route = Routes.CATEGORY,
                        arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
                        popEnterTransition = calmEnter,
                    ) { entry ->
                        val categoryId = entry.arguments?.getString("categoryId").orEmpty()
                        val category = book.category(categoryId)
                        if (category == null) {
                            MessageScreen(
                                title = stringResource(R.string.category_not_found),
                                body = stringResource(R.string.category_not_found_body),
                                actionLabel = stringResource(R.string.back),
                                onAction = { navController.popBackStack() },
                            )
                        } else {
                            CategoryScreen(
                                book = book,
                                category = category,
                                onBack = { navController.popBackStack() },
                                onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                                // One instance per destination: a fresh object on every
                            // recomposition would churn every card's parameters.
                            transition = remember(shared) { ChapterTransition(shared, this) },
                                entranceGate = categoryEntrance,
                            )
                        }
                    }

                    composable(
                        route = Routes.CHAPTER,
                        arguments = listOf(navArgument("chapterId") { type = NavType.IntType }),
                        enterTransition = calmEnter,
                        exitTransition = calmExit,
                        popEnterTransition = calmEnter,
                        popExitTransition = calmExit,
                    ) { entry ->
                        val chapterId = entry.arguments?.getInt("chapterId") ?: 0
                        val chapter = book.chapter(chapterId)
                        if (chapter == null) {
                            MessageScreen(
                                title = stringResource(R.string.chapter_not_found),
                                body = stringResource(R.string.chapter_not_found_body),
                                actionLabel = stringResource(R.string.back),
                                onAction = { navController.popBackStack() },
                            )
                        } else {
                            ChapterScreen(
                                book = book,
                                chapter = chapter,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                            onReadingProgress = viewModel::recordReading,
                                onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                                onResetCount = viewModel::resetCounter,
                                // One instance per destination: a fresh object on every
                            // recomposition would churn every card's parameters.
                            transition = remember(shared) { ChapterTransition(shared, this) },
                            )
                        }
                    }

                    composable(Routes.AZKAR) {
                        val azkarChapter = book.chapter(AZKAR_CHAPTER_ID)
                        if (azkarChapter == null) {
                            // The asset no longer has the chapter: leave rather
                            // than show an empty session.
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        } else {
                            AzkarScreen(
                                chapter = azkarChapter,
                                settings = settings,
                                onIncrement = viewModel::incrementAzkar,
                                onResetDua = viewModel::resetAzkarDua,
                                onResetSession = viewModel::resetAzkar,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }

                    composable(Routes.FAVORITES) {
                        FavoritesScreen(
                            book = book,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                            onResetCount = viewModel::resetCounter,
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            versionName = appVersion,
                            onBack = { navController.popBackStack() },
                            onThemeMode = viewModel::setThemeMode,
                            onArabicSize = viewModel::setArabicSize,
                            onAmharicSize = viewModel::setAmharicSize,
                            onShowArabic = viewModel::setShowArabic,
                            onShowTranslation = viewModel::setShowTranslation,
                            onShowTransliteration = viewModel::setShowTransliteration,
                            onResetCounters = viewModel::resetAllCounters,
                            onClearFavorites = viewModel::clearFavorites,
                            onOpenAbout = { navController.navigate(Routes.ABOUT) },
                        )
                    }

                    composable(Routes.ABOUT) {
                        AboutScreen(
                            appVersion = appVersion,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.TASBIH) {
                        TasbihScreen(
                            count = settings.tasbihCount,
                            onCount = { target ->
                                val next = (settings.tasbihCount + 1).coerceAtMost(target)
                                viewModel.setTasbihCount(next)
                            },
                            onReset = { viewModel.setTasbihCount(0) },
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
