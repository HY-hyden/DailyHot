package com.hongyang.dailyhot.ui.ranking

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HotSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RankingLimitTest {
    @Test
    fun keepsOnlyTopFifteenItemsPerSource() {
        val items = buildList {
            HotSource.entries.forEachIndexed { sourceIndex, source ->
                repeat(20) { index ->
                    add(
                        HotItemEntity(
                            id = (sourceIndex * 100L) + index,
                            date = "2026-12-07",
                            source = source.name,
                            rank = index + 1,
                            title = "${source.name}-$index",
                            normalizedTitle = "${source.name}-$index",
                            heat = 100L - index,
                            url = "https://example.com/$source/$index",
                            fetchedAt = 0,
                            isEntertainment = false,
                            relevanceTags = ""
                        )
                    )
                }
            }
        }

        val limited = limitPerSource(items)

        assertEquals(HotSource.entries.size * HotSource.MAX_ITEMS_PER_SOURCE, limited.size)
        HotSource.entries.forEach { source ->
            val sourceItems = limited.filter { it.source == source.name }
            assertEquals(HotSource.MAX_ITEMS_PER_SOURCE, sourceItems.size)
            assertTrue(sourceItems.all { it.rank <= HotSource.MAX_ITEMS_PER_SOURCE })
        }
    }
}