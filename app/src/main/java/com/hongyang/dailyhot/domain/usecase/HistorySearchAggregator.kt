package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HistorySearchResult

fun aggregateHistorySearchResults(items: List<HotItemEntity>): List<HistorySearchResult> =
    items.groupBy { it.source to it.normalizedTitle }
        .mapNotNull { (key, occurrences) ->
            val latest = occurrences.maxWithOrNull(
                compareBy<HotItemEntity> { it.date }.thenBy { it.fetchedAt }
            ) ?: return@mapNotNull null
            HistorySearchResult(
                source = key.first,
                normalizedTitle = key.second,
                title = latest.title,
                latestDate = latest.date,
                occurrenceCount = occurrences.map { it.date }.distinct().size,
                bestRank = occurrences.minOf { it.rank },
                maxHeat = occurrences.maxOf { it.heat },
                latestItem = latest
            )
        }
        .sortedWith(compareByDescending<HistorySearchResult> { it.latestDate }.thenBy { it.source })