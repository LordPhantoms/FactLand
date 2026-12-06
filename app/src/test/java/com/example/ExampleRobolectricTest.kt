package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.FactlandDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FactlandRepository
import com.example.data.seed.ContentPackCatalog
import com.example.model.FactlandCategories
import com.example.util.PersianTtsManager
import com.example.util.TtsPlaybackStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: FactlandDatabase
    private lateinit var repository: FactlandRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FactlandDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(context)
        repository = FactlandRepository(db.factlandDao(), prefs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app launcher name is FACTLAND`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("FACTLAND", appName)
    }

    @Test
    fun `offline seed populates all 12 categories, 8 packs, quiz, timeline, and truth or myth`() = runTest {
        repository.ensureSeeded()
        val facts = repository.allFacts.first()
        assertTrue(facts.size >= 36)

        val representedCategories = facts.map { it.fact.categoryId }.toSet()
        FactlandCategories.all.forEach { category ->
            assertTrue(
                "Missing facts for category ${category.id}",
                category.id in representedCategories
            )
        }

        val packs = repository.contentPacks.first()
        assertEquals(8, packs.count { it.isBuiltIn })

        val quiz = repository.quizQuestions.first()
        val quizCategories = quiz.map { it.categoryId }.toSet()
        FactlandCategories.all.forEach { category ->
            assertTrue(
                "Missing quiz questions for category ${category.id}",
                category.id in quizCategories
            )
        }

        val truthOrMyth = repository.truthOrMythItems.first()
        assertTrue(truthOrMyth.size >= 10)

        val timeline = repository.timelineEvents.first()
        val factIds = facts.map { it.fact.id }.toSet()
        assertTrue(timeline.any { it.eraGroup == "IRAN" })
        assertTrue(timeline.any { it.eraGroup == "WORLD" })
        timeline.forEach { event ->
            assertTrue(
                "Timeline event ${event.id} links to missing fact ${event.linkedFactId}",
                event.linkedFactId in factIds
            )
        }
    }

    @Test
    fun `persian search matches arabic yeh kaf and half-space variations`() = runTest {
        repository.ensureSeeded()
        val facts = repository.allFacts.first()

        val arabicResults = repository.filterFacts(facts, "كوروش")
        assertTrue(arabicResults.isNotEmpty())

        val spaced = repository.filterFacts(facts, "تخت جمشید")
        val zwnj = repository.filterFacts(facts, "تخت\u200Cجمشید")
        val compact = repository.filterFacts(facts, "تختجمشید")
        assertTrue(spaced.isNotEmpty())
        assertEquals(spaced.map { it.fact.id }, zwnj.map { it.fact.id })
        assertEquals(spaced.map { it.fact.id }, compact.map { it.fact.id })
    }

    @Test
    fun `bookmarks, reading history, and local recommendations work offline`() = runTest {
        repository.ensureSeeded()
        val facts = repository.allFacts.first()
        val targetId = facts.first().fact.id

        repository.toggleBookmark(targetId)
        assertTrue(repository.bookmarkedFacts.first().any { it.fact.id == targetId })
        repository.toggleBookmark(targetId)
        assertFalse(repository.bookmarkedFacts.first().any { it.fact.id == targetId })

        repository.recordFactRead(targetId)
        val history = repository.readHistory.first()
        assertEquals(1, history.size)
        assertEquals(targetId, history.first().fact.id)

        val recs = repository.computeLocalRecommendations(facts, history, limit = 5)
        assertTrue(recs.isNotEmpty())
        assertFalse(recs.any { it.fact.id == targetId })

        val picks = (1..10).mapNotNull { repository.pickRandomNonRepeatingFact(facts)?.fact?.id }
        assertEquals(10, picks.distinct().size)

        val dailyId = repository.resolveDailyFactId()
        assertNotNull(dailyId)
    }

    @Test
    fun `v2 personal notes, paragraph highlights, reading progress, and pack import work atomically`() = runTest {
        repository.ensureSeeded()
        val targetId = repository.allFacts.first().first().fact.id

        // Personal Notes CRUD & search
        repository.savePersonalNote(targetId, "نکته مهم درباره تاریخ ایران")
        val savedNotes = repository.allNotesWithFacts.first()
        assertEquals(1, savedNotes.size)
        assertEquals("نکته مهم درباره تاریخ ایران", savedNotes.first().note.noteText)
        assertEquals(1, repository.filterNotes(savedNotes, "تاريخ ايران").size)

        repository.deletePersonalNote(targetId)
        assertTrue(repository.allNotesWithFacts.first().isEmpty())

        // Paragraph Highlights
        repository.toggleParagraphHighlight(targetId, 0, "بند اول مقاله")
        assertEquals(1, repository.observeHighlightsForFact(targetId).first().size)
        repository.toggleParagraphHighlight(targetId, 0, "بند اول مقاله")
        assertTrue(repository.observeHighlightsForFact(targetId).first().isEmpty())

        // Reading Progress & Continue Reading
        repository.saveReadingProgress(targetId, scrollIndex = 3, scrollOffset = 120)
        val progress = repository.getReadingProgress(targetId)
        assertNotNull(progress)
        assertEquals(3, progress!!.scrollIndex)
        assertTrue(repository.continueReadingEntries.first().any { it.fact.id == targetId })

        // Pack Preview & Atomic Import
        val initialCount = repository.allFacts.first().size
        val preview = repository.previewPackJson(ContentPackCatalog.sampleJsonTemplate)
        assertTrue(preview.errors.isEmpty())
        val result = repository.confirmImportPack(preview)
        assertTrue(result.isSuccess)
        assertEquals(initialCount + 1, repository.allFacts.first().size)
        assertTrue(repository.contentPacks.first().any { it.id == "custom_persian_wonders_v1" })
    }

    @Test
    fun `room migration 1 to 2 preserves v1 facts bookmarks and history`() {
        val dbName = "migration_test_v1_to_v2.db"
        context.deleteDatabase(dbName)

        // Create a v1.0 SQLite DB manually and seed sample v1 records
        val helperConfig = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `facts` (
                            `id` TEXT NOT NULL, `title` TEXT NOT NULL, `shortSummary` TEXT NOT NULL,
                            `fullText` TEXT NOT NULL, `whyInteresting` TEXT NOT NULL, `additionalInfo` TEXT NOT NULL,
                            `categoryId` TEXT NOT NULL, `imageKey` TEXT NOT NULL, `sourceName` TEXT NOT NULL,
                            `sourceUrl` TEXT NOT NULL, `historicalPeriod` TEXT NOT NULL, `keywords` TEXT NOT NULL,
                            `relatedFactIds` TEXT NOT NULL, `contentType` TEXT NOT NULL, `verificationStatus` TEXT NOT NULL,
                            `isIranPick` INTEGER NOT NULL, `isFeaturedNew` INTEGER NOT NULL, `orderIndex` INTEGER NOT NULL,
                            `normalizedSearchBlob` TEXT NOT NULL, PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL("CREATE TABLE IF NOT EXISTS `bookmarks` (`factId` TEXT NOT NULL, `savedAt` INTEGER NOT NULL, PRIMARY KEY(`factId`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `read_history` (`factId` TEXT NOT NULL, `readAt` INTEGER NOT NULL, `readCount` INTEGER NOT NULL, PRIMARY KEY(`factId`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `truth_or_myth` (`id` TEXT NOT NULL, `claim` TEXT NOT NULL, `status` TEXT NOT NULL, `categoryId` TEXT NOT NULL, `explanation` TEXT NOT NULL, `sourceName` TEXT NOT NULL, `verificationNote` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quiz_questions` (`id` TEXT NOT NULL, `categoryId` TEXT NOT NULL, `question` TEXT NOT NULL, `option0` TEXT NOT NULL, `option1` TEXT NOT NULL, `option2` TEXT NOT NULL, `option3` TEXT NOT NULL, `correctIndex` INTEGER NOT NULL, `explanation` TEXT NOT NULL, `sourceName` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `timeline_events` (`id` TEXT NOT NULL, `eraGroup` TEXT NOT NULL, `periodTitle` TEXT NOT NULL, `civilization` TEXT NOT NULL, `dateLabel` TEXT NOT NULL, `shortDescription` TEXT NOT NULL, `linkedFactId` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`))")

                    db.execSQL("INSERT INTO facts VALUES ('v1_fact','عنوان قدیمی','خلاصه','متن','جالب','توضیح','ancient_iran','persia','منبع','','باستان','کلمه','','HISTORICAL','CONFIRMED_FACT',1,0,1,'عنوان قدیمی')")
                    db.execSQL("INSERT INTO bookmarks VALUES ('v1_fact', 1700000000000)")
                    db.execSQL("INSERT INTO read_history VALUES ('v1_fact', 1700000000000, 2)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(helperConfig)
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // Open with Room v2 + MIGRATION_1_2
        val migratedDb = Room.databaseBuilder(context, FactlandDatabase::class.java, dbName)
            .addMigrations(FactlandDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val dao = migratedDb.factlandDao()
        runTest {
            val facts = dao.getAllFactsSnapshot()
            assertEquals(1, facts.size)
            assertEquals("v1_fact", facts.first().id)
            assertEquals("core_v1", facts.first().packId)
            assertTrue(dao.isBookmarked("v1_fact"))
            assertEquals(2, dao.getHistoryForFact("v1_fact")?.readCount)
        }
        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `persian tts manager handles unavailable engine safely without crashing`() {
        val manager = PersianTtsManager(context)
        assertEquals(TtsPlaybackStatus.IDLE, manager.state.value.status)
        manager.start("iran_persepolis_tablets", listOf("آزمایش متن فارسی"), 1.0f)
        manager.pause()
        manager.stop()
        manager.release()
        assertEquals(TtsPlaybackStatus.IDLE, manager.state.value.status)
    }

    @Test
    fun `content pack importer validates schema, rejects invalid categories, and detects duplicates`() {
        val validPreview = com.example.util.ContentPackImporter.parseAndValidate(
            rawJson = ContentPackCatalog.sampleJsonTemplate,
            existingFactIds = setOf("iran_persepolis_tablets"),
            startOrderIndex = 38,
        )
        assertTrue(validPreview.errors.isEmpty())
        assertEquals(1, validPreview.newFactsToAdd.size)
        assertEquals("custom_astrolabe_01", validPreview.newFactsToAdd.first().id)

        val dupPreview = com.example.util.ContentPackImporter.parseAndValidate(
            rawJson = ContentPackCatalog.sampleJsonTemplate,
            existingFactIds = setOf("custom_astrolabe_01"),
            startOrderIndex = 38,
        )
        assertEquals(0, dupPreview.newFactsToAdd.size)
        assertEquals(listOf("custom_astrolabe_01"), dupPreview.duplicateIds)

        val badCategoryJson = """
            {
              "packId": "bad_pack",
              "titleFa": "بسته تست",
              "packVersion": 1,
              "defaultCategoryId": "non_existent_category",
              "facts": [{"id": "x1", "title": "t", "shortSummary": "s", "fullText": "f"}]
            }
        """.trimIndent()
        val badPreview = com.example.util.ContentPackImporter.parseAndValidate(badCategoryJson, emptySet(), 0)
        assertTrue(badPreview.errors.isNotEmpty())
        assertEquals(0, badPreview.newFactsToAdd.size)
    }
}
