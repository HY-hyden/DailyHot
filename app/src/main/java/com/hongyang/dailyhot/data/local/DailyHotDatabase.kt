package com.hongyang.dailyhot.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hongyang.dailyhot.data.local.dao.AiDao
import com.hongyang.dailyhot.data.local.dao.FavoriteDao
import com.hongyang.dailyhot.data.local.dao.HotlistDao
import com.hongyang.dailyhot.data.local.dao.NewsNoteDao
import com.hongyang.dailyhot.data.local.entity.AiConversationEntity
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity

@Database(
    entities = [
        DailySnapshotEntity::class,
        HotItemEntity::class,
        SourceStatusEntity::class,
        FavoriteEntity::class,
        NewsNoteEntity::class,
        AiConversationEntity::class,
        AiMessageEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class DailyHotDatabase : RoomDatabase() {
    abstract fun hotlistDao(): HotlistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun newsNoteDao(): NewsNoteDao
    abstract fun aiDao(): AiDao
}