package com.hongyang.dailyhot.data.repository

import androidx.room.withTransaction
import com.hongyang.dailyhot.data.local.DailyHotDatabase
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.SourceStatus
import com.hongyang.dailyhot.domain.model.SourceStatusType
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.util.normalizeTitle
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

    override fun observeSnapshots(): Flow<List<DailySnapshotEntity>> = dao.observeSnapshots()

    override fun observeDates(): Flow<List<String>> = dao.observeDatesWithItems()

    override fun observeItems(date: String): Flow<List<HotItemEntity>> = dao.observeItemsForDate(date)

    override fun observeStatuses(date: String): Flow<List<SourceStatusEntity>> = dao.observeStatusesForDate(date)

    override suspend fun snapshot(date: String): DailySnapshotEntity? = dao.snapshotForDate(date)

    override suspend fun items(date: String): List<HotItemEntity> = dao.itemsForDate(date)

    override suspend fun save(result: FetchResult, now: Long) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(now))
        val existingSnapshot = dao.snapshotForDate(date)
        val successfulSources = result.statuses.filter { it.status != SourceStatusType.FAILED }.map { it.source.name }.toSet()
        val existingStatuses = dao.statusesForDate(date).associateBy { it.source }
        val statusesToSave = result.statuses.map { status ->
            if (status.status == SourceStatusType.FAILED && existingStatuses[status.source.name]?.status == SourceStatusType.SUCCESS.name) {
                existingStatuses.getValue(status.source.name).copy(
                    status = SourceStatusType.PARTIAL.name,
                    errorMessage = status.message,
                    fetchedAt = status.fetchedAt
                )
            } else {
                status.toEntity(date)
            }
        }
        val itemsToSave = result.items
            .filter { it.source.name in successfulSources }
            .map { it.toEntity() }
        val allStatuses = existingStatuses.values.map { status ->
            statusesToSave.firstOrNull { it.source == status.source } ?: status
        } + statusesToSave.filter { status -> existingStatuses[status.source] == null }
        val failures = allStatuses.count { it.status == SourceStatusType.FAILED.name }
        val successes = allStatuses.count { it.status != SourceStatusType.FAILED.name }
        val snapshot = DailySnapshotEntity(
            date = date,
            createdAt = existingSnapshot?.createdAt ?: now,
            updatedAt = now,
            sourceSuccessCount = successes,
            sourceFailureCount = failures
        )

        database.withTransaction {
            dao.upsertSnapshot(snapshot)
            dao.upsertStatuses(statusesToSave)
            successfulSources.forEach { source -> dao.deleteItems(date, source) }
            if (itemsToSave.isNotEmpty()) dao.upsertItems(itemsToSave)
        }
    }
}

private fun HotItem.toEntity(): HotItemEntity = HotItemEntity(
    id = id,
    date = date,
    source = source.name,
    rank = rank,
    title = title,
    normalizedTitle = normalizeTitle(title),
    heat = heat,
    url = url,
    fetchedAt = fetchedAt,
    isEntertainment = isEntertainment,
    relevanceTags = relevanceTags.joinToString("|")
)

private fun SourceStatus.toEntity(date: String): SourceStatusEntity = SourceStatusEntity(
    date = date,
    source = source.name,
    status = status.name,
    errorMessage = message,
    fetchedAt = fetchedAt,
    itemCount = itemCount
)