package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.ai.AiNewsRef
import com.hongyang.dailyhot.domain.ai.trimContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiContextTest {
    @Test
    fun contextKeepsTopRankedItemsWhenLimitIsExceeded() {
        val items = (1..100).map { rank ->
            AiNewsRef("WEIBO", rank, "新闻$rank", 1000L - rank, "https://example.com/$rank", "2026-12-07")
        }
        val selected = trimContext(items, maxItems = 50, maxCharacters = 12_000)
        assertEquals(50, selected.size)
        assertEquals(1, selected.first().rank)
    }

    @Test
    fun contextStopsAtCharacterBudget() {
        val items = (1..20).map { rank ->
            AiNewsRef("WEIBO", rank, "很长的新闻标题".repeat(50), 1000L, "https://example.com/$rank", "2026-12-07")
        }
        val selected = trimContext(items, maxItems = 50, maxCharacters = 500)
        assertTrue(selected.sumOf { it.title.length } <= 500)
    }
}