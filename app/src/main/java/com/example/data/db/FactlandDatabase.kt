package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FactEntity::class,
        BookmarkEntity::class,
        ReadHistoryEntity::class,
        TruthMythEntity::class,
        QuizEntity::class,
        TimelineEntity::class,
        PersonalNoteEntity::class,
        FactHighlightEntity::class,
        ReadingProgressEntity::class,
        ContentPackEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class FactlandDatabase : RoomDatabase() {
    abstract fun factlandDao(): FactlandDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE facts ADD COLUMN packId TEXT NOT NULL DEFAULT 'core_v1'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_notes` (
                        `factId` TEXT NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `normalizedNoteBlob` TEXT NOT NULL,
                        PRIMARY KEY(`factId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `fact_highlights` (
                        `id` TEXT NOT NULL,
                        `factId` TEXT NOT NULL,
                        `paragraphIndex` INTEGER NOT NULL,
                        `excerpt` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reading_progress` (
                        `factId` TEXT NOT NULL,
                        `scrollIndex` INTEGER NOT NULL,
                        `scrollOffset` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`factId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `content_packs` (
                        `id` TEXT NOT NULL,
                        `titleFa` TEXT NOT NULL,
                        `descriptionFa` TEXT NOT NULL,
                        `packVersion` INTEGER NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `factCount` INTEGER NOT NULL,
                        `sourceSummary` TEXT NOT NULL,
                        `isBuiltIn` INTEGER NOT NULL,
                        `installedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: FactlandDatabase? = null

        fun getInstance(context: Context): FactlandDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FactlandDatabase::class.java,
                    "factland_encyclopedia.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
