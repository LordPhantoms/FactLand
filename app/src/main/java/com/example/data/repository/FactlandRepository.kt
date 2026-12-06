package com.example.data.repository

import com.example.data.db.BookmarkEntity
import com.example.data.db.ContentPackEntity
import com.example.data.db.ContinueReadingEntry
import com.example.data.db.FactEntity
import com.example.data.db.FactHighlightEntity
import com.example.data.db.FactWithBookmark
import com.example.data.db.FactlandDao
import com.example.data.db.HistoryEntryWithFact
import com.example.data.db.NoteWithFact
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.QuizEntity
import com.example.data.db.ReadHistoryEntity
import com.example.data.db.ReadingProgressEntity
import com.example.data.db.TimelineEntity
import com.example.data.db.TruthMythEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.seed.ContentPackCatalog
import com.example.data.seed.FactsSeedPart1
import com.example.data.seed.FactsSeedPart2
import com.example.data.seed.FactsSeedPart3
import com.example.data.seed.InteractiveSeedData
import com.example.model.ContentPackPreview
import com.example.util.ContentPackImporter
import com.example.util.PersianTextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class FactlandRepository(
    private val dao: FactlandDao,
    private val preferences: UserPreferencesRepository,
) {
    companion object {
        // Increment when expanding the bundled offline dataset (supports scaling to 5,000+ facts)
        const val CURRENT_DATASET_VERSION = 3
    }

    private val recentSurpriseIds = ArrayDeque<String>()

    val allFacts: Flow<List<FactWithBookmark>> = dao.observeAllFacts()
    val bookmarkedFacts: Flow<List<FactWithBookmark>> = dao.observeBookmarkedFacts()
    val readHistory: Flow<List<HistoryEntryWithFact>> = dao.observeReadHistory()
    val truthOrMythItems: Flow<List<TruthMythEntity>> = dao.observeTruthOrMythItems()
    val quizQuestions: Flow<List<QuizEntity>> = dao.observeQuizQuestions()
    val timelineEvents: Flow<List<TimelineEntity>> = dao.observeTimelineEvents()

    // v2.0 flows
    val allNotesWithFacts: Flow<List<NoteWithFact>> = dao.observeAllNotesWithFacts()
    val continueReadingEntries: Flow<List<ContinueReadingEntry>> = dao.observeContinueReading()
    val contentPacks: Flow<List<ContentPackEntity>> = dao.observeContentPacks()

    fun observeFactById(factId: String): Flow<FactWithBookmark?> = dao.observeFactById(factId)

    fun observeFactsByCategory(categoryId: String): Flow<List<FactWithBookmark>> =
        dao.observeFactsByCategory(categoryId)

    fun observeNoteForFact(factId: String): Flow<PersonalNoteEntity?> =
        dao.observeNoteForFact(factId)

    fun observeHighlightsForFact(factId: String): Flow<List<FactHighlightEntity>> =
        dao.observeHighlightsForFact(factId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val currentVersion = preferences.seededDatasetVersion.first()
        val existingCount = dao.getFactCount()
        if (currentVersion < CURRENT_DATASET_VERSION || existingCount == 0) {
            val allSeedFacts: List<FactEntity> =
                FactsSeedPart1.getFacts() + FactsSeedPart2.getFacts() + FactsSeedPart3.getFacts()
            dao.upsertFacts(allSeedFacts)
            dao.upsertTruthMythItems(InteractiveSeedData.getTruthOrMythItems())
            dao.upsertQuizQuestions(InteractiveSeedData.getQuizQuestions())
            dao.upsertTimelineEvents(InteractiveSeedData.getTimelineEvents())
            preferences.setSeededDatasetVersion(CURRENT_DATASET_VERSION)
        }
        val existingPacks = dao.observeContentPacks().first()
        if (existingPacks.none { it.isBuiltIn }) {
            dao.upsertContentPacks(ContentPackCatalog.getBuiltInPacks())
        }
    }

    suspend fun resolveDailyFactId(): String? = withContext(Dispatchers.IO) {
        val all = dao.getAllFactsSnapshot()
        if (all.isEmpty()) return@withContext null
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        preferences.getOrUpdateDailyFactId(todayKey, all.map { it.id })
    }

    fun pickRandomNonRepeatingFact(facts: List<FactWithBookmark>): FactWithBookmark? {
        if (facts.isEmpty()) return null
        if (facts.size == 1) return facts.first()

        val maxBuffer = minOf(12, facts.size - 1)
        val candidates = facts.filter { it.fact.id !in recentSurpriseIds }
        val pool = candidates.ifEmpty {
            recentSurpriseIds.clear()
            facts
        }
        val picked = pool[Random.nextInt(pool.size)]
        recentSurpriseIds.addLast(picked.fact.id)
        while (recentSurpriseIds.size > maxBuffer) {
            recentSurpriseIds.removeFirst()
        }
        return picked
    }

    fun computeLocalRecommendations(
        allFacts: List<FactWithBookmark>,
        history: List<HistoryEntryWithFact>,
        limit: Int = 5,
    ): List<FactWithBookmark> {
        if (allFacts.isEmpty()) return emptyList()
        if (history.isEmpty()) {
            return allFacts
                .filter { it.fact.isFeaturedNew || it.fact.isIranPick }
                .distinctBy { it.fact.categoryId }
                .take(limit)
                .ifEmpty { allFacts.take(limit) }
        }

        val readIds = history.map { it.fact.id }.toSet()
        val categoryWeights = mutableMapOf<String, Int>()
        val keywordTokens = mutableSetOf<String>()

        history.take(10).forEachIndexed { idx, item ->
            val recencyWeight = (10 - idx).coerceAtLeast(1)
            categoryWeights[item.fact.categoryId] =
                (categoryWeights[item.fact.categoryId] ?: 0) + recencyWeight
            item.fact.keywords
                .split("،", ",")
                .map { PersianTextNormalizer.normalize(it) }
                .filter { it.length >= 2 }
                .forEach { keywordTokens.add(it) }
        }

        val unread = allFacts.filter { it.fact.id !in readIds }
        val pool = unread.ifEmpty { allFacts }

        return pool.sortedByDescending { item ->
            var score = (categoryWeights[item.fact.categoryId] ?: 0) * 3
            val itemKeywords = item.fact.keywords
                .split("،", ",")
                .map { PersianTextNormalizer.normalize(it) }
            score += itemKeywords.count { it in keywordTokens } * 4
            if (item.fact.isFeaturedNew) score += 1
            score
        }.take(limit)
    }

    fun filterFacts(
        facts: List<FactWithBookmark>,
        query: String,
        categoryId: String? = null,
        contentType: String? = null,
        onlyIran: Boolean = false,
    ): List<FactWithBookmark> {
        return facts.filter { item ->
            val matchesCategory = categoryId == null || item.fact.categoryId == categoryId
            val matchesType = contentType == null || item.fact.contentType == contentType
            val matchesIran = !onlyIran || item.fact.isIranPick
            val matchesQuery = query.isBlank() ||
                PersianTextNormalizer.matches(item.fact.normalizedSearchBlob, query)
            matchesCategory && matchesType && matchesIran && matchesQuery
        }
    }

    fun filterNotes(notes: List<NoteWithFact>, query: String): List<NoteWithFact> {
        if (query.isBlank()) return notes
        return notes.filter { item ->
            PersianTextNormalizer.matches(
                PersianTextNormalizer.buildSearchBlob(item.factTitle, item.note.noteText),
                query,
            )
        }
    }

    suspend fun toggleBookmark(factId: String) = withContext(Dispatchers.IO) {
        if (dao.isBookmarked(factId)) {
            dao.deleteBookmark(factId)
        } else {
            dao.insertBookmark(BookmarkEntity(factId = factId, savedAt = System.currentTimeMillis()))
        }
    }

    suspend fun clearAllBookmarks() = withContext(Dispatchers.IO) {
        dao.clearAllBookmarks()
    }

    suspend fun recordFactRead(factId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getHistoryForFact(factId)
        val count = (existing?.readCount ?: 0) + 1
        dao.upsertReadHistory(
            ReadHistoryEntity(
                factId = factId,
                readAt = System.currentTimeMillis(),
                readCount = count,
            )
        )
    }

    suspend fun deleteHistoryItem(factId: String) = withContext(Dispatchers.IO) {
        dao.deleteHistoryItem(factId)
    }

    suspend fun clearAllHistory() = withContext(Dispatchers.IO) {
        dao.clearAllHistory()
    }

    // --- v2.0: Personal Notes ---
    suspend fun savePersonalNote(factId: String, rawText: String) = withContext(Dispatchers.IO) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            dao.deletePersonalNote(factId)
        } else {
            dao.upsertPersonalNote(
                PersonalNoteEntity(
                    factId = factId,
                    noteText = trimmed,
                    updatedAt = System.currentTimeMillis(),
                    normalizedNoteBlob = PersianTextNormalizer.buildSearchBlob(trimmed),
                )
            )
        }
    }

    suspend fun deletePersonalNote(factId: String) = withContext(Dispatchers.IO) {
        dao.deletePersonalNote(factId)
    }

    // --- v2.0: Paragraph Highlights ---
    suspend fun toggleParagraphHighlight(
        factId: String,
        paragraphIndex: Int,
        excerpt: String,
    ) = withContext(Dispatchers.IO) {
        val highlightId = "${factId}_p$paragraphIndex"
        val current = dao.observeHighlightsForFact(factId).first()
        if (current.any { it.id == highlightId }) {
            dao.deleteHighlight(highlightId)
        } else {
            dao.upsertHighlight(
                FactHighlightEntity(
                    id = highlightId,
                    factId = factId,
                    paragraphIndex = paragraphIndex,
                    excerpt = excerpt.take(160),
                    createdAt = System.currentTimeMillis(),
                )
            )
        }
    }

    // --- v2.0: Reading Progress ---
    suspend fun getReadingProgress(factId: String): ReadingProgressEntity? =
        withContext(Dispatchers.IO) {
            dao.getReadingProgress(factId)
        }

    suspend fun saveReadingProgress(
        factId: String,
        scrollIndex: Int,
        scrollOffset: Int,
    ) = withContext(Dispatchers.IO) {
        dao.upsertReadingProgress(
            ReadingProgressEntity(
                factId = factId,
                scrollIndex = scrollIndex,
                scrollOffset = scrollOffset,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    // --- v2.0: Content Pack Import ---
    suspend fun previewPackJson(rawJson: String): ContentPackPreview =
        withContext(Dispatchers.IO) {
            val existingIds = dao.getAllFactIds().toSet()
            val maxOrder = dao.getMaxFactOrderIndex()
            ContentPackImporter.parseAndValidate(
                rawJson = rawJson,
                existingFactIds = existingIds,
                startOrderIndex = maxOrder,
            )
        }

    suspend fun confirmImportPack(preview: ContentPackPreview): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(preview.packId.isNotBlank() && preview.titleFa.isNotBlank()) {
                    "مشخصات بسته ناقص است."
                }
                require(preview.newFactsToAdd.isNotEmpty()) {
                    "هیچ فکت جدید و معتبری برای افزودن وجود ندارد."
                }
                val packEntity = ContentPackImporter.buildPackEntity(preview)
                dao.importPackTransaction(packEntity, preview.newFactsToAdd)
                preview.newFactsToAdd.size
            }
        }
}
