package com.hongyang.dailyhot.domain.repository

import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun observeFavorites(): Flow<List<FavoriteEntity>>
    fun observeIsFavorite(item: HotItemEntity): Flow<Boolean>
    suspend fun find(source: String, normalizedTitle: String): FavoriteEntity?
    suspend fun toggle(item: HotItemEntity, note: String = ""): Boolean
    suspend fun setNote(id: Long, note: String)
    suspend fun setSummary(id: Long, summary: String?)
    suspend fun remove(id: Long)
}