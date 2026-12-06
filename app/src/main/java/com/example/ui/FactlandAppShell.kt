package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.seed.AtlasSeedData
import com.example.data.seed.InfographicSeedData
import com.example.data.seed.SpaceSeedData
import com.example.model.FactlandCategories
import com.example.ui.navigation.Routes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.ContentPacksScreen
import com.example.ui.screens.CountryDetailScreen
import com.example.ui.screens.FactDetailScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImportPackScreen
import com.example.ui.screens.InfographicDetailScreen
import com.example.ui.screens.PersonalNotesScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReadingSettingsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SourcesPolicyScreen
import com.example.ui.screens.SpaceBodyDetailScreen
import com.example.ui.screens.SpaceExplorerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.screens.TruthOrMythScreen
import com.example.ui.screens.VisualFactsScreen
import com.example.ui.theme.CrimsonSoftGlow
import com.example.ui.theme.DividerDark
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PureWhite
import com.example.util.ShareCardRenderer
import kotlinx.coroutines.launch

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val primaryTabs = listOf(
    BottomTab(Routes.HOME, "خانه", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(Routes.CATEGORIES, "دسته‌بندی‌ها", Icons.Rounded.Category, Icons.Outlined.Category),
    BottomTab(Routes.SEARCH, "جست‌وجو", Icons.Rounded.Search, Icons.Outlined.Search),
    BottomTab(Routes.SAVED, "ذخیره‌شده‌ها", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    BottomTab(Routes.SETTINGS, "تنظیمات", Icons.Rounded.Settings, Icons.Outlined.Settings),
)

@Composable
fun FactlandAppShell(
    viewModel: FactlandViewModel,
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = LocalAnimationsEnabled.current

    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    val homeFeedState by viewModel.homeFeedState.collectAsStateWithLifecycle()
    val allFacts by viewModel.allFacts.collectAsStateWithLifecycle()
    val bookmarkedFacts by viewModel.bookmarkedFacts.collectAsStateWithLifecycle()
    val filteredBookmarks by viewModel.filteredBookmarkedFacts.collectAsStateWithLifecycle()
    val readHistory by viewModel.readHistory.collectAsStateWithLifecycle()
    val truthOrMythItems by viewModel.truthOrMythItems.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val timelineEvents by viewModel.timelineEvents.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()

    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotesWithFacts.collectAsStateWithLifecycle()
    val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val notesSearchQuery by viewModel.notesSearchQuery.collectAsStateWithLifecycle()
    val contentPacks by viewModel.contentPacks.collectAsStateWithLifecycle()
    val packPreview by viewModel.packPreview.collectAsStateWithLifecycle()
    val importStatusMessage by viewModel.importStatusMessage.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchScope by viewModel.searchScope.collectAsStateWithLifecycle()
    val searchCategoryFilter by viewModel.searchCategoryFilter.collectAsStateWithLifecycle()
    val searchTypeFilter by viewModel.searchTypeFilter.collectAsStateWithLifecycle()
    val searchIranOnly by viewModel.searchIranOnly.collectAsStateWithLifecycle()
    val multiSearchResults by viewModel.multiScopeSearchResults.collectAsStateWithLifecycle()

    val savedSearchQuery by viewModel.savedSearchQuery.collectAsStateWithLifecycle()
    val savedSortOrder by viewModel.savedSortOrder.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showPrimaryNav = currentRoute in primaryTabs.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavigationRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showPrimaryNav && !useNavigationRail) {
                    Column {
                        HorizontalDivider(color = DividerDark, thickness = 1.dp)
                        NavigationBar(
                            containerColor = ObsidianCard,
                            contentColor = PureWhite,
                            tonalElevation = 0.dp,
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NeonCrimson,
                                        selectedTextColor = NeonCrimson,
                                        indicatorColor = CrimsonSoftGlow,
                                        unselectedIconColor = MutedGray,
                                        unselectedTextColor = MutedGray,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showPrimaryNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = ObsidianCard,
                        contentColor = PureWhite,
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCrimson,
                                    selectedTextColor = NeonCrimson,
                                    indicatorColor = CrimsonSoftGlow,
                                    unselectedIconColor = MutedGray,
                                    unselectedTextColor = MutedGray,
                                ),
                            )
                        }
                    }
                    VerticalDivider(color = DividerDark, modifier = Modifier.fillMaxHeight())
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 900.dp),
                        enterTransition = {
                            if (animationsEnabled) fadeIn(tween(220)) else EnterTransition.None
                        },
                        exitTransition = {
                            if (animationsEnabled) fadeOut(tween(180)) else ExitTransition.None
                        },
                        popEnterTransition = {
                            if (animationsEnabled) fadeIn(tween(200)) else EnterTransition.None
                        },
                        popExitTransition = {
                            if (animationsEnabled) fadeOut(tween(180)) else ExitTransition.None
                        },
                    ) {
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                isDataReady = isInitialized,
                                onFinished = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable(Routes.HOME) {
                            HomeScreen(
                                feedState = homeFeedState,
                                onFactClick = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onSurpriseMe = { viewModel.triggerSurpriseMe() },
                                onDismissSurprise = { viewModel.dismissSurprisePreview() },
                                onCategoryClick = { catId ->
                                    navController.navigate(Routes.categoryDetail(catId))
                                },
                                onViewAllCategories = { navigateToTab(Routes.CATEGORIES) },
                                onOpenSearch = { navigateToTab(Routes.SEARCH) },
                                onOpenSaved = { navigateToTab(Routes.SAVED) },
                                onOpenSettings = { navigateToTab(Routes.SETTINGS) },
                                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                                onOpenTruthOrMyth = { navController.navigate(Routes.TRUTH_OR_MYTH) },
                                onOpenQuiz = { navController.navigate(Routes.QUIZ) },
                                onOpenTimeline = { navController.navigate(Routes.TIMELINE) },
                                onOpenAtlas = { navController.navigate(Routes.ATLAS) },
                                onOpenSpace = { navController.navigate(Routes.SPACE) },
                                onOpenVisualFacts = { navController.navigate(Routes.VISUAL_FACTS) },
                                onOpenNotes = { navController.navigate(Routes.NOTES) },
                                onOpenContentPacks = { navController.navigate(Routes.CONTENT_PACKS) },
                                onShareFact = { factItem ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareFactAsCard(context, factItem.fact)
                                    }
                                },
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoriesScreen(
                                allFacts = allFacts,
                                onCategoryClick = { catId ->
                                    navController.navigate(Routes.categoryDetail(catId))
                                },
                            )
                        }

                        composable(Routes.SEARCH) {
                            SearchScreen(
                                query = searchQuery,
                                selectedScope = searchScope,
                                selectedCategoryId = searchCategoryFilter,
                                selectedType = searchTypeFilter,
                                iranOnly = searchIranOnly,
                                multiResults = multiSearchResults,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onScopeChange = { viewModel.updateSearchScope(it) },
                                onCategoryFilterChange = { viewModel.updateSearchCategoryFilter(it) },
                                onTypeFilterChange = { viewModel.updateSearchTypeFilter(it) },
                                onToggleIranOnly = { viewModel.toggleSearchIranOnly() },
                                onClearAll = { viewModel.clearSearchFilters() },
                                onFactClick = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                                onCategoryClick = { catId ->
                                    navController.navigate(Routes.categoryDetail(catId))
                                },
                                onCountryClick = { countryId ->
                                    navController.navigate(Routes.countryDetail(countryId))
                                },
                                onSpaceBodyClick = { bodyId ->
                                    navController.navigate(Routes.spaceDetail(bodyId))
                                },
                                onInfographicClick = { infoId ->
                                    navController.navigate(Routes.infographicDetail(infoId))
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareFact = { factItem ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareFactAsCard(context, factItem.fact)
                                    }
                                },
                            )
                        }

                        composable(Routes.SAVED) {
                            SavedScreen(
                                savedFacts = filteredBookmarks,
                                searchQuery = savedSearchQuery,
                                sortOrder = savedSortOrder,
                                onSearchQueryChange = { viewModel.updateSavedSearchQuery(it) },
                                onSortOrderChange = { viewModel.updateSavedSortOrder(it) },
                                onFactClick = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareFact = { factItem ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareFactAsCard(context, factItem.fact)
                                    }
                                },
                                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                                onExploreCategories = { navigateToTab(Routes.CATEGORIES) },
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = userSettings,
                                savedCount = bookmarkedFacts.size,
                                historyCount = readHistory.size,
                                notesCount = allNotes.size,
                                packsCount = contentPacks.size,
                                onFontScaleChange = { viewModel.setFontScale(it) },
                                onAnimationsToggle = { viewModel.setAnimationsEnabled(it) },
                                onCompactCardsToggle = { viewModel.setCompactCards(it) },
                                onOpenReadingSettings = { navController.navigate(Routes.READING_SETTINGS) },
                                onOpenNotes = { navController.navigate(Routes.NOTES) },
                                onOpenContentPacks = { navController.navigate(Routes.CONTENT_PACKS) },
                                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                                onClearHistory = { viewModel.clearAllHistory() },
                                onClearBookmarks = { viewModel.clearAllBookmarks() },
                                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                                onOpenSourcesPolicy = { navController.navigate(Routes.SOURCES_POLICY) },
                            )
                        }

                        composable(
                            route = Routes.CATEGORY_DETAIL,
                            arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
                        ) { entry ->
                            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
                            val category = FactlandCategories.findById(categoryId)
                                ?: FactlandCategories.all.first()
                            val factsInCategory = remember(allFacts, category.id) {
                                allFacts.filter { it.fact.categoryId == category.id }
                            }
                            CategoryDetailScreen(
                                category = category,
                                factsInCategory = factsInCategory,
                                onBack = { navController.popBackStack() },
                                onFactClick = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareFact = { factItem ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareFactAsCard(context, factItem.fact)
                                    }
                                },
                            )
                        }

                        composable(
                            route = Routes.FACT_DETAIL,
                            arguments = listOf(navArgument("factId") { type = NavType.StringType }),
                        ) { entry ->
                            val factId = entry.arguments?.getString("factId").orEmpty()
                            val factItem by viewModel.observeFact(factId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            val noteForFact by viewModel.observeNoteForFact(factId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            val highlightsForFact by viewModel.observeHighlightsForFact(factId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())

                            FactDetailScreen(
                                factItem = factItem,
                                allFacts = allFacts,
                                personalNote = noteForFact,
                                highlights = highlightsForFact,
                                ttsState = ttsState,
                                distractionFree = userSettings.distractionFreeReading,
                                loadInitialProgress = { viewModel.getReadingProgress(it) },
                                onSaveReadingProgress = { id, idx, off ->
                                    viewModel.saveReadingProgress(id, idx, off)
                                },
                                onToggleDistractionFree = { viewModel.setDistractionFreeReading(it) },
                                onToggleParagraphHighlight = { id, pIdx, excerpt ->
                                    viewModel.toggleParagraphHighlight(id, pIdx, excerpt)
                                },
                                onSavePersonalNote = { id, text -> viewModel.savePersonalNote(id, text) },
                                onDeletePersonalNote = { id -> viewModel.deletePersonalNote(id) },
                                onStartTts = { id, chunks -> viewModel.startTts(id, chunks) },
                                onPauseTts = { viewModel.pauseTts() },
                                onResumeTts = { viewModel.resumeTts() },
                                onStopTts = { viewModel.stopTts() },
                                onTtsRateChange = { viewModel.updateTtsRate(it) },
                                onBack = { navController.popBackStack() },
                                onRecordRead = { viewModel.recordFactRead(it) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareCard = { item ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareFactAsCard(context, item.fact)
                                    }
                                },
                                onShareText = { item ->
                                    ShareCardRenderer.shareFactAsText(context, item.fact)
                                },
                                onOpenRelatedFact = { relatedId ->
                                    navController.navigate(Routes.factDetail(relatedId))
                                },
                                onOpenCategory = { catId ->
                                    navController.navigate(Routes.categoryDetail(catId))
                                },
                            )
                        }

                        // v2.0 Atlas Routes
                        composable(Routes.ATLAS) {
                            AtlasScreen(
                                onBackClick = { navController.popBackStack() },
                                onOpenCountry = { countryId ->
                                    navController.navigate(Routes.countryDetail(countryId))
                                },
                            )
                        }
                        composable(
                            route = Routes.COUNTRY_DETAIL,
                            arguments = listOf(navArgument("countryId") { type = NavType.StringType }),
                        ) { entry ->
                            val countryId = entry.arguments?.getString("countryId").orEmpty()
                            val country = AtlasSeedData.findById(countryId)
                            CountryDetailScreen(
                                country = country,
                                allFacts = allFacts,
                                onBackClick = { navController.popBackStack() },
                                onOpenFact = { factId -> navController.navigate(Routes.factDetail(factId)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareCountry = { target ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareCountryAsCard(context, target)
                                    }
                                },
                            )
                        }

                        // v2.0 Space Explorer Routes
                        composable(Routes.SPACE) {
                            SpaceExplorerScreen(
                                onBackClick = { navController.popBackStack() },
                                onOpenSpaceBody = { bodyId ->
                                    navController.navigate(Routes.spaceDetail(bodyId))
                                },
                            )
                        }
                        composable(
                            route = Routes.SPACE_DETAIL,
                            arguments = listOf(navArgument("bodyId") { type = NavType.StringType }),
                        ) { entry ->
                            val bodyId = entry.arguments?.getString("bodyId").orEmpty()
                            val body = SpaceSeedData.findById(bodyId)
                            SpaceBodyDetailScreen(
                                body = body,
                                allFacts = allFacts,
                                onBackClick = { navController.popBackStack() },
                                onOpenFact = { factId -> navController.navigate(Routes.factDetail(factId)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareSpaceBody = { target ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareSpaceBodyAsCard(context, target)
                                    }
                                },
                            )
                        }

                        // v2.0 Visual Facts / Infographics Routes
                        composable(Routes.VISUAL_FACTS) {
                            VisualFactsScreen(
                                onBackClick = { navController.popBackStack() },
                                onOpenInfographic = { infoId ->
                                    navController.navigate(Routes.infographicDetail(infoId))
                                },
                            )
                        }
                        composable(
                            route = Routes.INFOGRAPHIC_DETAIL,
                            arguments = listOf(navArgument("infographicId") { type = NavType.StringType }),
                        ) { entry ->
                            val infoId = entry.arguments?.getString("infographicId").orEmpty()
                            val item = InfographicSeedData.findById(infoId)
                            InfographicDetailScreen(
                                item = item,
                                allFacts = allFacts,
                                onBackClick = { navController.popBackStack() },
                                onOpenFact = { factId -> navController.navigate(Routes.factDetail(factId)) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onShareInfographic = { target ->
                                    coroutineScope.launch {
                                        ShareCardRenderer.shareInfographicAsCard(context, target)
                                    }
                                },
                            )
                        }

                        // v2.0 Notes, Content Packs, Import & Reading Settings
                        composable(Routes.NOTES) {
                            PersonalNotesScreen(
                                notes = filteredNotes,
                                searchQuery = notesSearchQuery,
                                onSearchQueryChange = { viewModel.updateNotesSearchQuery(it) },
                                onOpenFact = { factId -> navController.navigate(Routes.factDetail(factId)) },
                                onSaveNote = { id, text -> viewModel.savePersonalNote(id, text) },
                                onDeleteNote = { id -> viewModel.deletePersonalNote(id) },
                                onBackClick = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.CONTENT_PACKS) {
                            ContentPacksScreen(
                                packs = contentPacks,
                                totalFactsCount = allFacts.size,
                                onBackClick = { navController.popBackStack() },
                                onOpenImportScreen = { navController.navigate(Routes.IMPORT_PACK) },
                                onOpenCategory = { catId ->
                                    navController.navigate(Routes.categoryDetail(catId))
                                },
                            )
                        }

                        composable(Routes.IMPORT_PACK) {
                            ImportPackScreen(
                                preview = packPreview,
                                importStatusMessage = importStatusMessage,
                                onPreviewRawJson = { viewModel.previewPackFromJson(it) },
                                onConfirmImport = { viewModel.confirmPackImport() },
                                onClearPreview = { viewModel.clearPackPreview() },
                                onBackClick = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.READING_SETTINGS) {
                            ReadingSettingsScreen(
                                settings = userSettings,
                                onFontScaleChange = { viewModel.setFontScale(it) },
                                onLineSpacingChange = { viewModel.setLineSpacing(it) },
                                onDistractionFreeToggle = { viewModel.setDistractionFreeReading(it) },
                                onTtsRateChange = { viewModel.updateTtsRate(it) },
                                onBackClick = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.HISTORY) {
                            HistoryScreen(
                                historyItems = readHistory,
                                onBack = { navController.popBackStack() },
                                onFactClick = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                                onDeleteItem = { viewModel.deleteHistoryItem(it) },
                                onClearAll = { viewModel.clearAllHistory() },
                            )
                        }

                        composable(Routes.TRUTH_OR_MYTH) {
                            TruthOrMythScreen(
                                items = truthOrMythItems,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.QUIZ) {
                            QuizScreen(
                                questions = quizQuestions,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.TIMELINE) {
                            TimelineScreen(
                                events = timelineEvents,
                                onBack = { navController.popBackStack() },
                                onOpenFact = { factId ->
                                    navController.navigate(Routes.factDetail(factId))
                                },
                            )
                        }

                        composable(Routes.ABOUT) {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.SOURCES_POLICY) {
                            SourcesPolicyScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
