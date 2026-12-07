package com.hongyang.dailyhot.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsNoteDao {
    @Query("SELECT * FROM news_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NewsNoteEntity>>

    @Query("SELECT * FROM news_notes WHERE source = :source AND normalizedTitle = :normalizedTitle LIMIT 1")
    suspend fun find(source: String, normalizedTitle: String): NewsNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NewsNoteEntity): Long

    @Delete
    suspend fun delete(note: NewsNoteEntity)

    @Query("SELECT * FROM news_notes")
    suspend fun allNow(): List<NewsNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NewsNoteEntity>)
}