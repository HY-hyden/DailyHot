package com.hongyang.dailyhot.domain.repository

import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.HistoryDateSummary
import kotlinx.coroutines.flow.Flow

interface HotlistRepository {
    fun observeSnapshots(): Flow<List<DailySnapshotEntity>>
    fun observeDates(): Flow<List<String>>
    fun observeHistoryDates(): Flow<List<HistoryDateSummary>>
    fun searchItems(query: String, limit: Int = 100): Flow<List<HotItemEntity>>
    fun observeItems(date: String): Flow<List<HotItemEntity>>
    fun observeStatuses(date: String): Flow<List<SourceStatusEntity>>
    suspend fun snapshot(date: String): DailySnapshotEntity?
    suspend fun items(date: String): List<HotItemEntity>
    suspend fun save(result: FetchResult, now: Long = System.currentTimeMillis())
}