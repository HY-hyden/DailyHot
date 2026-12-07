package com.hongyang.dailyhot.data.repository

import androidx.room.withTransaction
import com.hongyang.dailyhot.data.local.DailyHotDatabase
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.HistoryDateSummary
import com.hongyang.dailyhot.domain.model.SourceStatusType
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.usecase.mergeSnapshot
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HotlistRepositoryImpl @Inject constructor(
    private val database: DailyHotDatabase
) : HotlistRepository {
    private val dao = database.hotlistDao()
    private val favoriteDao = database.favoriteDao()

    override fun observeSnapshots(): Flow<List<DailySnapshotEntity>> = dao.observeSnapshots()

    override fun observeDates(): Flow<List<String>> = dao.observeDatesWithItems()

    override fun observeHistoryDates(): Flow<List<HistoryDateSummary>> = dao.observeHistoryDates()

    override fun searchItems(query: String, limit: Int): Flow<List<HotItemEntity>> =
        dao.searchItems(query, limit)

    override fun observeItems(date: String): Flow<List<HotItemEntity>> = dao.observeItemsForDate(date)

    override fun observeStatuses(date: String): Flow<List<SourceStatusEntity>> = dao.observeStatusesForDate(date)

    override suspend fun snapshot(date: String): DailySnapshotEntity? = dao.snapshotForDate(date)

    override suspend fun items(date: String): List<HotItemEntity> = dao.itemsForDate(date)

    override suspend fun save(result: FetchResult, now: Long) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(now))
        val existingSnapshot = dao.snapshotForDate(date)
        val merged = mergeSnapshot(
            date = date,
            existingItems = dao.itemsForDate(date),
            existingStatuses = dao.statusesForDate(date),
            result = result
        )
        val snapshot = DailySnapshotEntity(
            date = date,
            createdAt = existingSnapshot?.createdAt ?: now,
            updatedAt = now,
            sourceSuccessCount = merged.statuses.count { it.status != SourceStatusType.FAILED.name },
            sourceFailureCount = merged.statuses.count { it.status == SourceStatusType.FAILED.name }
        )

        database.withTransaction {
            dao.upsertSnapshot(snapshot)
            dao.upsertStatuses(merged.statuses)
            dao.deleteItemsForDate(date)
            if (merged.items.isNotEmpty()) dao.upsertItems(merged.items)
            merged.items.forEach { item ->
                favoriteDao.updateLatest(
                    source = item.source,
                    normalizedTitle = item.normalizedTitle,
                    date = item.date,
                    heat = item.heat,
                    rank = item.rank
                )
            }
        }
    }
}