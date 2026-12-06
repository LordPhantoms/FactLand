package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FactlandDao {

    @Query(
        """
        SELECT f.*, EXISTS(SELECT 1 FROM bookmarks b WHERE b.factId = f.id) AS isBookmarked
        FROM facts f
        ORDER BY f.orderIndex ASC
        """
    )
    fun observeAllFacts(): Flow<List<FactWithBookmark>>

    @Query(
        """
        SELECT f.*, EXISTS(SELECT 1 FROM bookmarks b WHERE b.factId = f.id) AS isBookmarked
        FROM facts f
        WHERE f.id = :factId
        LIMIT 1
        """
    )
    fun observeFactById(factId: String): Flow<FactWithBookmark?>

    @Query(
        """
        SELECT f.*, EXISTS(SELECT 1 FROM bookmarks b WHERE b.factId = f.id) AS isBookmarked
        FROM facts f
        WHERE f.categoryId = :categoryId
        ORDER BY f.orderIndex ASC
        """
    )
    fun observeFactsByCategory(categoryId: String): Flow<List<FactWithBookmark>>

    @Query(
        """
        SELECT f.*, 1 AS isBookmarked
        FROM facts f
        INNER JOIN bookmarks b ON b.factId = f.id
        ORDER BY b.savedAt DESC
        """
    )
    fun observeBookmarkedFacts(): Flow<List<FactWithBookmark>>

    @Query(
        """
        SELECT f.*, h.readAt AS readAt, h.readCount AS readCount,
               EXISTS(SELECT 1 FROM bookmarks b WHERE b.factId = f.id) AS isBookmarked
        FROM facts f
        INNER JOIN read_history h ON h.factId = f.id
        ORDER BY h.readAt DESC
        """
    )
    fun observeReadHistory(): Flow<List<HistoryEntryWithFact>>

    @Query("SELECT * FROM truth_or_myth ORDER BY orderIndex ASC")
    fun observeTruthOrMythItems(): Flow<List<TruthMythEntity>>

    @Query("SELECT * FROM quiz_questions ORDER BY orderIndex ASC")
    fun observeQuizQuestions(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM timeline_events ORDER BY sortOrder ASC")
    fun observeTimelineEvents(): Flow<List<TimelineEntity>>

    @Query("SELECT COUNT(*) FROM facts")
    suspend fun getFactCount(): Int

    @Query("SELECT COALESCE(MAX(orderIndex), 0) FROM facts")
    suspend fun getMaxFactOrderIndex(): Int

    @Query("SELECT id FROM facts")
    suspend fun getAllFactIds(): List<String>

    @Query("SELECT * FROM facts ORDER BY orderIndex ASC")
    suspend fun getAllFactsSnapshot(): List<FactEntity>

    @Query("SELECT * FROM read_history WHERE factId = :factId LIMIT 1")
    suspend fun getHistoryForFact(factId: String): ReadHistoryEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE factId = :factId)")
    suspend fun isBookmarked(factId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFacts(facts: List<FactEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFactsIgnoreDuplicates(facts: List<FactEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTruthMythItems(items: List<TruthMythEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuizQuestions(questions: List<QuizEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimelineEvents(events: List<TimelineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE factId = :factId")
    suspend fun deleteBookmark(factId: String)

    @Query("DELETE FROM bookmarks")
    suspend fun clearAllBookmarks()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadHistory(entry: ReadHistoryEntity)

    @Query("DELETE FROM read_history WHERE factId = :factId")
    suspend fun deleteHistoryItem(factId: String)

    @Query("DELETE FROM read_history")
    suspend fun clearAllHistory()

    // --- v2.0: Personal Notes ---
    @Query(
        """
        SELECT n.*, f.title AS factTitle, f.categoryId AS categoryId
        FROM personal_notes n
        INNER JOIN facts f ON f.id = n.factId
        ORDER BY n.updatedAt DESC
        """
    )
    fun observeAllNotesWithFacts(): Flow<List<NoteWithFact>>

    @Query("SELECT * FROM personal_notes WHERE factId = :factId LIMIT 1")
    fun observeNoteForFact(factId: String): Flow<PersonalNoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE factId = :factId")
    suspend fun deletePersonalNote(factId: String)

    // --- v2.0: Paragraph Highlights ---
    @Query("SELECT * FROM fact_highlights WHERE factId = :factId ORDER BY paragraphIndex ASC")
    fun observeHighlightsForFact(factId: String): Flow<List<FactHighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(highlight: FactHighlightEntity)

    @Query("DELETE FROM fact_highlights WHERE id = :highlightId")
    suspend fun deleteHighlight(highlightId: String)

    // --- v2.0: Reading Progress ---
    @Query("SELECT * FROM reading_progress WHERE factId = :factId LIMIT 1")
    suspend fun getReadingProgress(factId: String): ReadingProgressEntity?

    @Query(
        """
        SELECT f.*, r.scrollIndex AS scrollIndex, r.scrollOffset AS scrollOffset, r.updatedAt AS updatedAt
        FROM reading_progress r
        INNER JOIN facts f ON f.id = r.factId
        WHERE r.scrollIndex > 0 OR r.scrollOffset > 80
        ORDER BY r.updatedAt DESC
        LIMIT 5
        """
    )
    fun observeContinueReading(): Flow<List<ContinueReadingEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    // --- v2.0: Offline Content Packs ---
    @Query("SELECT * FROM content_packs ORDER BY isBuiltIn DESC, installedAt DESC")
    fun observeContentPacks(): Flow<List<ContentPackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContentPacks(packs: List<ContentPackEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContentPack(pack: ContentPackEntity)

    @Transaction
    suspend fun importPackTransaction(
        pack: ContentPackEntity,
        newFacts: List<FactEntity>,
    ) {
        if (newFacts.isNotEmpty()) {
            insertFactsIgnoreDuplicates(newFacts)
        }
        upsertContentPack(pack)
    }
}
