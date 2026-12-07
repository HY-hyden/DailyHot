package com.hongyang.dailyhot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.HistoryDateSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface HotlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshot(snapshot: DailySnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<HotItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatuses(statuses: List<SourceStatusEntity>)

    @Query("SELECT * FROM daily_snapshots ORDER BY date DESC")
    fun observeSnapshots(): Flow<List<DailySnapshotEntity>>

    @Query("SELECT * FROM daily_snapshots WHERE date = :date")
    suspend fun snapshotForDate(date: String): DailySnapshotEntity?

    @Query("SELECT * FROM hot_items WHERE date = :date ORDER BY source, rank")
    fun observeItemsForDate(date: String): Flow<List<HotItemEntity>>

    @Query("SELECT * FROM hot_items WHERE date = :date ORDER BY source, rank")
    suspend fun itemsForDate(date: String): List<HotItemEntity>

    @Query("SELECT * FROM source_statuses WHERE date = :date ORDER BY source")
    fun observeStatusesForDate(date: String): Flow<List<SourceStatusEntity>>

    @Query("SELECT * FROM source_statuses WHERE date = :date ORDER BY source")
    suspend fun statusesForDate(date: String): List<SourceStatusEntity>

    @Query("DELETE FROM hot_items WHERE date = :date AND source = :source")
    suspend fun deleteItems(date: String, source: String)

    @Query("DELETE FROM hot_items WHERE date = :date")
    suspend fun deleteItemsForDate(date: String)

    @Query("SELECT DISTINCT date FROM hot_items ORDER BY date DESC")
    fun observeDatesWithItems(): Flow<List<String>>

    @Query("SELECT date, COUNT(*) AS itemCount, MAX(fetchedAt) AS updatedAt FROM hot_items GROUP BY date ORDER BY date DESC")
    fun observeHistoryDates(): Flow<List<HistoryDateSummary>>

    @Query("SELECT * FROM hot_items WHERE title LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY date DESC, source, rank LIMIT :limit")
    fun searchItems(query: String, limit: Int): Flow<List<HotItemEntity>>
    @Query("SELECT * FROM daily_snapshots")
    suspend fun allSnapshots(): List<DailySnapshotEntity>

    @Query("SELECT * FROM hot_items")
    suspend fun allItems(): List<HotItemEntity>

    @Query("SELECT * FROM source_statuses")
    suspend fun allStatuses(): List<SourceStatusEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshots(items: List<DailySnapshotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatuses(items: List<SourceStatusEntity>)}