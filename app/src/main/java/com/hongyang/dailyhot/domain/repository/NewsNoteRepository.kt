package com.hongyang.dailyhot.domain.repository

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import kotlinx.coroutines.flow.Flow

interface NewsNoteRepository {
    fun observeAll(): Flow<List<NewsNoteEntity>>
    suspend fun save(item: HotItemEntity, content: String)
    suspend fun update(note: NewsNoteEntity, content: String, tags: List<String>)
    suspend fun remove(note: NewsNoteEntity)
}