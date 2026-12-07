package com.hongyang.dailyhot.ui.ranking

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HotSource

fun limitPerSource(
    items: List<HotItemEntity>,
    limit: Int = HotSource.MAX_ITEMS_PER_SOURCE
): List<HotItemEntity> = items
    .groupBy { it.source }
    .values
    .flatMap { sourceItems -> sourceItems.sortedBy { it.rank }.take(limit) }

fun normalizedHeatScores(items: List<HotItemEntity>): Map<Long, Int> {
    val maxima = items.groupBy { it.source }.mapValues { (_, sourceItems) ->
        sourceItems.maxOfOrNull { it.heat } ?: 0L
    }
    return items.associate { item ->
        val max = maxima[item.source] ?: 0L
        item.id to if (max <= 0L || item.heat <= 0L) 0 else ((item.heat * 100.0) / max).toInt().coerceIn(0, 100)
    }
}

fun sortByNormalizedHeat(
    items: List<HotItemEntity>,
    scores: Map<Long, Int>
): List<HotItemEntity> = items.sortedWith(
    compareByDescending<HotItemEntity> { scores[it.id] ?: 0 }
        .thenByDescending { it.heat }
        .thenBy { HotSource.entries.indexOf(HotSource.fromStorage(it.source)) }
        .thenBy { it.rank }
)