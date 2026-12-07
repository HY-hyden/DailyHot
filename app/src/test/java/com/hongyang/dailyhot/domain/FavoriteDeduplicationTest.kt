package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.repository.favoriteForItem
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteDeduplicationTest {
    @Test
    fun sameSourceAndNormalizedTitle_updatesExistingFavorite() {
        val first = favoriteForItem(
            item = hotItem(date = "2026-12-07", rank = 5, heat = 100),
            existing = null,
            now = 1_000L
        )
        val updated = favoriteForItem(
            item = hotItem(date = "2026-12-08", rank = 2, heat = 300),
            existing = first,
            now = 2_000L
        )

        assertEquals(first.id, updated.id)
        assertEquals("2026-12-07", updated.firstListedDate)
        assertEquals("2026-12-08", updated.latestListedDate)
        assertEquals(300, updated.latestHeat)
        assertEquals(2, updated.latestRank)
        assertEquals(1_000L, updated.favoriteAt)
    }

    private fun hotItem(date: String, rank: Int, heat: Long) = HotItemEntity(
        id = "$date-$rank".hashCode().toLong(),
        date = date,
        source = "WEIBO",
        rank = rank,
        title = "AI 新模型发布",
        normalizedTitle = "ai新模型发布",
        heat = heat,
        url = "https://example.com/news",
        fetchedAt = 1,
        isEntertainment = false,
        relevanceTags = "AI/科技"
    )
}