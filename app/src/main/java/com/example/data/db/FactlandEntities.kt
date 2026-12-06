package com.example.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "facts")
data class FactEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortSummary: String,
    val fullText: String,
    val whyInteresting: String,
    val additionalInfo: String,
    val categoryId: String,
    val imageKey: String,
    val sourceName: String,
    val sourceUrl: String,
    val historicalPeriod: String,
    val keywords: String,
    val relatedFactIds: String,
    val contentType: String,
    val verificationStatus: String,
    val isIranPick: Boolean,
    val isFeaturedNew: Boolean,
    val orderIndex: Int,
    val normalizedSearchBlob: String,
    @ColumnInfo(defaultValue = "core_v1")
    val packId: String = "core_v1",
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val factId: String,
    val savedAt: Long,
)

@Entity(tableName = "read_history")
data class ReadHistoryEntity(
    @PrimaryKey val factId: String,
    val readAt: Long,
    val readCount: Int = 1,
)

@Entity(tableName = "truth_or_myth")
data class TruthMythEntity(
    @PrimaryKey val id: String,
    val claim: String,
    val status: String,
    val categoryId: String,
    val explanation: String,
    val sourceName: String,
    val verificationNote: String,
    val orderIndex: Int,
)

@Entity(tableName = "quiz_questions")
data class QuizEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val question: String,
    val option0: String,
    val option1: String,
    val option2: String,
    val option3: String,
    val correctIndex: Int,
    val explanation: String,
    val sourceName: String,
    val orderIndex: Int,
)

@Entity(tableName = "timeline_events")
data class TimelineEntity(
    @PrimaryKey val id: String,
    val eraGroup: String, // "IRAN" or "WORLD"
    val periodTitle: String,
    val civilization: String,
    val dateLabel: String,
    val shortDescription: String,
    val linkedFactId: String,
    val sortOrder: Int,
)

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
    @PrimaryKey val factId: String,
    val noteText: String,
    val updatedAt: Long,
    val normalizedNoteBlob: String,
)

@Entity(tableName = "fact_highlights")
data class FactHighlightEntity(
    @PrimaryKey val id: String,
    val factId: String,
    val paragraphIndex: Int,
    val excerpt: String,
    val createdAt: Long,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val factId: String,
    val scrollIndex: Int,
    val scrollOffset: Int,
    val updatedAt: Long,
)

@Entity(tableName = "content_packs")
data class ContentPackEntity(
    @PrimaryKey val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val packVersion: Int,
    val categoryId: String,
    val factCount: Int,
    val sourceSummary: String,
    val isBuiltIn: Boolean,
    val installedAt: Long,
)

data class FactWithBookmark(
    @Embedded val fact: FactEntity,
    val isBookmarked: Boolean,
)

data class HistoryEntryWithFact(
    @Embedded val fact: FactEntity,
    val readAt: Long,
    val readCount: Int,
    val isBookmarked: Boolean,
)

data class NoteWithFact(
    @Embedded val note: PersonalNoteEntity,
    val factTitle: String,
    val categoryId: String,
)

data class ContinueReadingEntry(
    @Embedded val fact: FactEntity,
    val scrollIndex: Int,
    val scrollOffset: Int,
    val updatedAt: Long,
)
