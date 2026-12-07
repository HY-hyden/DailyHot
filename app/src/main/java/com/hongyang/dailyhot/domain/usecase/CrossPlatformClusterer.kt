package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.CrossPlatformHotspot
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.normalizeTitle

fun clusterCrossPlatformHotspots(
    items: List<HotItemEntity>,
    normalizedScores: Map<Long, Int>
): List<CrossPlatformHotspot> {
    val clusters = mutableListOf<MutableList<HotItemEntity>>()
    items.sortedByDescending { it.heat }.forEach { item ->
        val existing = clusters.firstOrNull { cluster ->
            cluster.none { it.source == item.source } &&
                cluster.any { similarTitle(it.title, item.title) }
        }
        if (existing == null) {
            clusters += mutableListOf(item)
        } else {
            existing += item
        }
    }
    return clusters
        .filter { cluster -> cluster.map { it.source }.distinct().size >= 2 }
        .map { cluster ->
            val score = cluster.sumOf { normalizedScores[it.id] ?: 0 } / cluster.size +
                cluster.map { it.source }.distinct().size * 100
            CrossPlatformHotspot(
                title = cluster.maxBy { it.heat }.title,
                items = cluster.sortedByDescending { it.heat },
                sourceNames = cluster.map { HotSource.fromStorage(it.source).displayName }.distinct(),
                score = score
            )
        }
        .sortedByDescending { it.score }
}

private fun similarTitle(first: String, second: String): Boolean {
    val a = normalizeTitle(first)
    val b = normalizeTitle(second)
    if (a.length < 4 || b.length < 4) return false
    val shorter = minOf(a.length, b.length)
    if (shorter >= 5 && (a.contains(b) || b.contains(a))) return true
    val aGrams = charBigrams(a)
    val bGrams = charBigrams(b)
    if (aGrams.isEmpty() || bGrams.isEmpty()) return false
    val common = aGrams.intersect(bGrams).size
    val union = aGrams.union(bGrams).size
    return common >= 3 && common.toDouble() / union >= 0.32
}

private fun charBigrams(value: String): Set<String> =
    value.windowed(2, 1).toSet()