package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.usecase.aggregateHistorySearchResults
import org.junit.Assert.assertEquals
import org.junit.Test

class HistorySearchAggregatorTest {
    @Test
    fun groupsRepeatedStoryAcrossDates() {
        val items = listOf(
            item(1, "2026-12-06", 8, 100),
            item(2, "2026-12-07", 2, 300)
        )

        val result = aggregateHistorySearchResults(items).single()

        assertEquals(2, result.occurrenceCount)
        assertEquals("2026-12-07", result.latestDate)
        assertEquals(2, result.bestRank)
        assertEquals(300, result.maxHeat)
    }

    private fun item(id: Long, date: String, rank: Int, heat: Long) = HotItemEntity(
        id = id,
        date = date,
        source = "WEIBO",
        rank = rank,
        title = "同一新闻",
        normalizedTitle = "同一新闻",
        heat = heat,
        url = "https://example.com/$id",
        fetchedAt = id,
        isEntertainment = false,
        relevanceTags = ""
    )
}