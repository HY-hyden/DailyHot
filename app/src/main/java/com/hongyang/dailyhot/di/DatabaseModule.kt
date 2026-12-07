package com.hongyang.dailyhot.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hongyang.dailyhot.data.local.DailyHotDatabase
import com.hongyang.dailyhot.data.local.dao.AiDao
import com.hongyang.dailyhot.data.local.dao.FavoriteDao
import com.hongyang.dailyhot.data.local.dao.HotlistDao
import com.hongyang.dailyhot.data.local.dao.NewsNoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `news_notes` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `source` TEXT NOT NULL,
                    `normalizedTitle` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `url` TEXT NOT NULL,
                    `content` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    `lastListedDate` TEXT NOT NULL,
                    `lastHeat` INTEGER NOT NULL,
                    `lastRank` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_news_notes_source_normalizedTitle` ON `news_notes` (`source`, `normalizedTitle`)"
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_news_notes_updatedAt` ON `news_notes` (`updatedAt`)"
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE `news_notes` ADD COLUMN `tags` TEXT NOT NULL DEFAULT ''")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DailyHotDatabase =
        Room.databaseBuilder(context, DailyHotDatabase::class.java, "dailyhot.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun provideHotlistDao(database: DailyHotDatabase): HotlistDao = database.hotlistDao()

    @Provides
    fun provideFavoriteDao(database: DailyHotDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideNewsNoteDao(database: DailyHotDatabase): NewsNoteDao = database.newsNoteDao()

    @Provides
    fun provideAiDao(database: DailyHotDatabase): AiDao = database.aiDao()
}