package com.hongyang.dailyhot.data.repository

import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.util.normalizeTitle

internal fun favoriteForItem(
    item: HotItemEntity,
    existing: FavoriteEntity?,
    now: Long
): FavoriteEntity = if (existing == null) {
    FavoriteEntity(
        source = item.source,
        normalizedTitle = normalizeTitle(item.title),
        title = item.title,
        url = item.url,
        note = "",
        favoriteAt = now,
        firstListedDate = item.date,
        latestListedDate = item.date,
        latestHeat = item.heat,
        latestRank = item.rank,
        aiSummary = null
    )
} else {
    existing.copy(
        title = item.title,
        url = item.url,
        latestListedDate = item.date,
        latestHeat = item.heat,
        latestRank = item.rank
    )
}