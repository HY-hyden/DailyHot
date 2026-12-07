package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.SourceStatus
import com.hongyang.dailyhot.domain.model.SourceStatusType
import com.hongyang.dailyhot.domain.util.normalizeTitle

data class MergedSnapshot(
    val items: List<HotItemEntity>,
    val statuses: List<SourceStatusEntity>
)

fun mergeSnapshot(
    date: String,
    existingItems: List<HotItemEntity>,
    existingStatuses: List<SourceStatusEntity>,
    result: FetchResult
): MergedSnapshot {
    val successfulSources = result.statuses
        .filter { it.status != SourceStatusType.FAILED }
        .map { it.source.name }
        .toSet()

    val mergedItems = existingItems.filterNot { it.source in successfulSources } + result.items
        .filter { it.source.name in successfulSources }
        .map { it.toEntity() }

    val statusesBySource = existingStatuses.associateBy { it.source }.toMutableMap()
    result.statuses.forEach { status ->
        statusesBySource[status.source.name] = status.toEntity(date)
    }

    return MergedSnapshot(
        items = mergedItems.distinctBy { it.source to it.normalizedTitle }.sortedWith(
            compareBy<HotItemEntity> { it.source }.thenBy { it.rank }
        ),
        statuses = statusesBySource.values.sortedBy { it.source }
    )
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