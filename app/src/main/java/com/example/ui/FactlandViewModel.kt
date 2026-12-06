package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.ContentPackEntity
import com.example.data.db.ContinueReadingEntry
import com.example.data.db.FactHighlightEntity
import com.example.data.db.FactWithBookmark
import com.example.data.db.HistoryEntryWithFact
import com.example.data.db.NoteWithFact
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.QuizEntity
import com.example.data.db.ReadingProgressEntity
import com.example.data.db.TimelineEntity
import com.example.data.db.TruthMythEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.repository.FactlandRepository
import com.example.data.seed.AtlasSeedData
import com.example.data.seed.InfographicSeedData
import com.example.data.seed.SpaceSeedData
import com.example.model.AtlasCountry
import com.example.model.CategoryInfo
import com.example.model.ContentPackPreview
import com.example.model.FactlandCategories
import com.example.model.FontScaleOption
import com.example.model.InfographicItem
import com.example.model.LineSpacingOption
import com.example.model.SpaceBody
import com.example.util.PersianTextNormalizer
import com.example.util.PersianTtsManager
import com.example.util.TtsUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SavedSortOrder(val labelFa: String) {
    NEWEST_SAVED("جدیدترین ذخیره‌شده"),
    TITLE_ASC("مرتب‌سازی الفبایی"),
    CATEGORY("بر اساس دسته‌بندی"),
}

enum class SearchScope(val labelFa: String) {
    ALL("همه بخش‌ها"),
    FACTS("حقایق"),
    CATEGORIES("دسته‌بندی‌ها"),
    ATLAS("اطلس جهان"),
    SPACE("فضا و نجوم"),
    INFOGRAPHICS("فکت تصویری"),
    NOTES("یادداشت‌های من"),
}

data class MultiScopeSearchResults(
    val facts: List<FactWithBookmark> = emptyList(),
    val categories: List<CategoryInfo> = emptyList(),
    val countries: List<AtlasCountry> = emptyList(),
    val spaceBodies: List<SpaceBody> = emptyList(),
    val infographics: List<InfographicItem> = emptyList(),
    val notes: List<NoteWithFact> = emptyList(),
) {
    val totalCount: Int
        get() = facts.size + categories.size + countries.size +
            spaceBodies.size + infographics.size + notes.size
}

data class HomeFeedState(
    val isReady: Boolean = false,
    val dailyFact: FactWithBookmark? = null,
    val newestFacts: List<FactWithBookmark> = emptyList(),
    val iranPicks: List<FactWithBookmark> = emptyList(),
    val recommendedFacts: List<FactWithBookmark> = emptyList(),
    val continueReading: List<ContinueReadingEntry> = emptyList(),
    val latestNotes: List<NoteWithFact> = emptyList(),
    val totalFactCount: Int = 0,
    val surpriseFact: FactWithBookmark? = null,
)

class FactlandViewModel(
    private val repository: FactlandRepository,
    private val preferences: UserPreferencesRepository,
    private val ttsManager: PersianTtsManager? = null,
) : ViewModel() {

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _dailyFactId = MutableStateFlow<String?>(null)
    private val _surpriseFact = MutableStateFlow<FactWithBookmark?>(null)

    val userSettings: StateFlow<UserSettings> = preferences.userSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    val ttsState: StateFlow<TtsUiState> = ttsManager?.state
        ?: MutableStateFlow(TtsUiState()).asStateFlow()

    val allFacts: StateFlow<List<FactWithBookmark>> = repository.allFacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val bookmarkedFacts: StateFlow<List<FactWithBookmark>> = repository.bookmarkedFacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val readHistory: StateFlow<List<HistoryEntryWithFact>> = repository.readHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val truthOrMythItems: StateFlow<List<TruthMythEntity>> = repository.truthOrMythItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val quizQuestions: StateFlow<List<QuizEntity>> = repository.quizQuestions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val timelineEvents: StateFlow<List<TimelineEntity>> = repository.timelineEvents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    // v2.0 Personal Notes, Continue Reading & Content Packs
    val allNotesWithFacts: StateFlow<List<NoteWithFact>> = repository.allNotesWithFacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val continueReadingEntries: StateFlow<List<ContinueReadingEntry>> =
        repository.continueReadingEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val contentPacks: StateFlow<List<ContentPackEntity>> = repository.contentPacks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _notesSearchQuery = MutableStateFlow("")
    val notesSearchQuery: StateFlow<String> = _notesSearchQuery.asStateFlow()

    val filteredNotes: StateFlow<List<NoteWithFact>> = combine(
        allNotesWithFacts,
        _notesSearchQuery,
    ) { notes, query ->
        repository.filterNotes(notes, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val homeFeedState: StateFlow<HomeFeedState> = combine(
        combine(allFacts, readHistory, continueReadingEntries, allNotesWithFacts) { f, h, c, n ->
            Quad(f, h, c, n)
        },
        _dailyFactId,
        _surpriseFact,
        _isInitialized,
    ) { quad, dailyId, surprise, ready ->
        val (facts, history, continueEntries, notes) = quad
        val daily = facts.firstOrNull { it.fact.id == dailyId } ?: facts.firstOrNull()
        val newest = facts.filter { it.fact.isFeaturedNew }.ifEmpty { facts.take(6) }
        val iran = facts.filter { it.fact.isIranPick }
        val recommended = repository.computeLocalRecommendations(facts, history, limit = 5)
        HomeFeedState(
            isReady = ready && facts.isNotEmpty(),
            dailyFact = daily,
            newestFacts = newest,
            iranPicks = iran,
            recommendedFacts = recommended,
            continueReading = continueEntries,
            latestNotes = notes.take(3),
            totalFactCount = facts.size,
            surpriseFact = surprise,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeFeedState(),
    )

    // Search state (Multi-scope v2.0)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchScope = MutableStateFlow(SearchScope.ALL)
    val searchScope: StateFlow<SearchScope> = _searchScope.asStateFlow()

    private val _searchCategoryFilter = MutableStateFlow<String?>(null)
    val searchCategoryFilter: StateFlow<String?> = _searchCategoryFilter.asStateFlow()

    private val _searchTypeFilter = MutableStateFlow<String?>(null)
    val searchTypeFilter: StateFlow<String?> = _searchTypeFilter.asStateFlow()

    private val _searchIranOnly = MutableStateFlow(false)
    val searchIranOnly: StateFlow<Boolean> = _searchIranOnly.asStateFlow()

    val searchResults: StateFlow<List<FactWithBookmark>> = combine(
        allFacts,
        _searchQuery,
        _searchCategoryFilter,
        _searchTypeFilter,
        _searchIranOnly,
    ) { facts, query, categoryId, contentType, iranOnly ->
        repository.filterFacts(
            facts = facts,
            query = query,
            categoryId = categoryId,
            contentType = contentType,
            onlyIran = iranOnly,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val multiScopeSearchResults: StateFlow<MultiScopeSearchResults> = combine(
        searchResults,
        allNotesWithFacts,
        _searchQuery,
        _searchScope,
    ) { filteredFacts, notes, query, scope ->
        val showFacts = scope == SearchScope.ALL || scope == SearchScope.FACTS
        val showCats = scope == SearchScope.ALL || scope == SearchScope.CATEGORIES
        val showAtlas = scope == SearchScope.ALL || scope == SearchScope.ATLAS
        val showSpace = scope == SearchScope.ALL || scope == SearchScope.SPACE
        val showInfo = scope == SearchScope.ALL || scope == SearchScope.INFOGRAPHICS
        val showNotes = scope == SearchScope.ALL || scope == SearchScope.NOTES

        val matchedCategories = if (!showCats) emptyList() else {
            if (query.isBlank()) FactlandCategories.all
            else FactlandCategories.all.filter { cat ->
                PersianTextNormalizer.matches(
                    PersianTextNormalizer.buildSearchBlob(cat.titleFa, cat.subtitleFa),
                    query,
                )
            }
        }
        val matchedCountries = if (!showAtlas) emptyList() else AtlasSeedData.search(query)
        val matchedSpace = if (!showSpace) emptyList() else SpaceSeedData.search(query)
        val matchedInfo = if (!showInfo) emptyList() else InfographicSeedData.search(query)
        val matchedNotes = if (!showNotes) emptyList() else repository.filterNotes(notes, query)

        MultiScopeSearchResults(
            facts = if (showFacts) filteredFacts else emptyList(),
            categories = matchedCategories,
            countries = matchedCountries,
            spaceBodies = matchedSpace,
            infographics = matchedInfo,
            notes = matchedNotes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MultiScopeSearchResults(),
    )

    // Saved bookmarks filter/sort state
    private val _savedSearchQuery = MutableStateFlow("")
    val savedSearchQuery: StateFlow<String> = _savedSearchQuery.asStateFlow()

    private val _savedSortOrder = MutableStateFlow(SavedSortOrder.NEWEST_SAVED)
    val savedSortOrder: StateFlow<SavedSortOrder> = _savedSortOrder.asStateFlow()

    val filteredBookmarkedFacts: StateFlow<List<FactWithBookmark>> = combine(
        bookmarkedFacts,
        _savedSearchQuery,
        _savedSortOrder,
    ) { saved, query, sort ->
        val filtered = if (query.isBlank()) {
            saved
        } else {
            repository.filterFacts(saved, query)
        }
        when (sort) {
            SavedSortOrder.NEWEST_SAVED -> filtered
            SavedSortOrder.TITLE_ASC -> filtered.sortedBy { it.fact.title }
            SavedSortOrder.CATEGORY -> filtered.sortedBy { it.fact.categoryId }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    // Offline Content Pack Importer state
    private val _packPreview = MutableStateFlow<ContentPackPreview?>(null)
    val packPreview: StateFlow<ContentPackPreview?> = _packPreview.asStateFlow()

    private val _importStatusMessage = MutableStateFlow<String?>(null)
    val importStatusMessage: StateFlow<String?> = _importStatusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _dailyFactId.value = repository.resolveDailyFactId()
            _isInitialized.value = true
        }
    }

    fun observeFact(factId: String): Flow<FactWithBookmark?> = repository.observeFactById(factId)

    fun observeNoteForFact(factId: String): Flow<PersonalNoteEntity?> =
        repository.observeNoteForFact(factId)

    fun observeHighlightsForFact(factId: String): Flow<List<FactHighlightEntity>> =
        repository.observeHighlightsForFact(factId)

    suspend fun getReadingProgress(factId: String): ReadingProgressEntity? =
        repository.getReadingProgress(factId)

    fun saveReadingProgress(factId: String, scrollIndex: Int, scrollOffset: Int) {
        viewModelScope.launch {
            repository.saveReadingProgress(factId, scrollIndex, scrollOffset)
        }
    }

    fun savePersonalNote(factId: String, text: String) {
        viewModelScope.launch {
            repository.savePersonalNote(factId, text)
        }
    }

    fun deletePersonalNote(factId: String) {
        viewModelScope.launch {
            repository.deletePersonalNote(factId)
        }
    }

    fun toggleParagraphHighlight(factId: String, paragraphIndex: Int, excerpt: String) {
        viewModelScope.launch {
            repository.toggleParagraphHighlight(factId, paragraphIndex, excerpt)
        }
    }

    // TTS Controls
    fun startTts(factId: String, paragraphs: List<String>) {
        ttsManager?.start(factId, paragraphs, userSettings.value.ttsSpeechRate)
    }

    fun pauseTts() {
        ttsManager?.pause()
    }

    fun resumeTts() {
        ttsManager?.resume()
    }

    fun stopTts() {
        ttsManager?.stop()
    }

    fun updateTtsRate(rate: Float) {
        ttsManager?.setSpeechRate(rate)
        viewModelScope.launch { preferences.setTtsSpeechRate(rate) }
    }

    // Content Pack Import
    fun previewPackFromJson(rawJson: String) {
        _importStatusMessage.value = null
        viewModelScope.launch {
            _packPreview.value = repository.previewPackJson(rawJson)
        }
    }

    fun confirmPackImport() {
        val current = _packPreview.value ?: return
        viewModelScope.launch {
            val result = repository.confirmImportPack(current)
            result.onSuccess { count ->
                _importStatusMessage.value =
                    "بسته «${current.titleFa}» با ${PersianTextNormalizer.toPersianDigits(count)} فکت جدید با موفقیت اضافه شد."
                _packPreview.value = null
            }.onFailure { err ->
                _importStatusMessage.value = null
                _packPreview.value = current.copy(
                    errors = current.errors + (err.localizedMessage ?: "خطا در ثبت بسته")
                )
            }
        }
    }

    fun clearPackPreview() {
        _packPreview.value = null
        _importStatusMessage.value = null
    }

    fun updateNotesSearchQuery(query: String) {
        _notesSearchQuery.value = query
    }

    fun triggerSurpriseMe(): FactWithBookmark? {
        val picked = repository.pickRandomNonRepeatingFact(allFacts.value)
        _surpriseFact.value = picked
        return picked
    }

    fun dismissSurprisePreview() {
        _surpriseFact.value = null
    }

    fun toggleBookmark(factId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(factId)
        }
    }

    fun recordFactRead(factId: String) {
        viewModelScope.launch {
            repository.recordFactRead(factId)
        }
    }

    fun deleteHistoryItem(factId: String) {
        viewModelScope.launch {
            repository.deleteHistoryItem(factId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }

    fun clearAllBookmarks() {
        viewModelScope.launch {
            repository.clearAllBookmarks()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchScope(scope: SearchScope) {
        _searchScope.value = scope
    }

    fun updateSearchCategoryFilter(categoryId: String?) {
        _searchCategoryFilter.value = categoryId
    }

    fun updateSearchTypeFilter(typeName: String?) {
        _searchTypeFilter.value = typeName
    }

    fun toggleSearchIranOnly() {
        _searchIranOnly.value = !_searchIranOnly.value
    }

    fun clearSearchFilters() {
        _searchQuery.value = ""
        _searchScope.value = SearchScope.ALL
        _searchCategoryFilter.value = null
        _searchTypeFilter.value = null
        _searchIranOnly.value = false
    }

    fun updateSavedSearchQuery(query: String) {
        _savedSearchQuery.value = query
    }

    fun updateSavedSortOrder(order: SavedSortOrder) {
        _savedSortOrder.value = order
    }

    fun setFontScale(option: FontScaleOption) {
        viewModelScope.launch { preferences.setFontScale(option) }
    }

    fun setLineSpacing(option: LineSpacingOption) {
        viewModelScope.launch { preferences.setLineSpacing(option) }
    }

    fun setDistractionFreeReading(enabled: Boolean) {
        viewModelScope.launch { preferences.setDistractionFreeReading(enabled) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setAnimationsEnabled(enabled) }
    }

    fun setCompactCards(compact: Boolean) {
        viewModelScope.launch { preferences.setCompactCards(compact) }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager?.release()
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    class Factory(
        private val repository: FactlandRepository,
        private val preferences: UserPreferencesRepository,
        private val ttsManager: PersianTtsManager? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FactlandViewModel(repository, preferences, ttsManager) as T
        }
    }
}
