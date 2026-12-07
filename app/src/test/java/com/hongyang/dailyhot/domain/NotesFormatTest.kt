package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.util.buildNotesMarkdown
import com.hongyang.dailyhot.domain.util.formatNoteTags
import com.hongyang.dailyhot.domain.util.parseNoteTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotesFormatTest {
    @Test
    fun tagsRoundTripAndMarkdownContainsNoteData() {
        val tags = parseNoteTags("经济| 政策 |经济")
        assertEquals(listOf("经济", "政策"), tags)
        assertEquals("经济|政策", formatNoteTags(tags))

        val note = NewsNoteEntity(
            id = 1,
            source = "WEIBO",
            normalizedTitle = "测试新闻",
            title = "测试新闻",
            url = "https://example.com",
            content = "这是我的感想",
            tags = "经济|政策",
            createdAt = 1,
            updatedAt = 2,
            lastListedDate = "2026-12-07",
            lastHeat = 10,
            lastRank = 1
        )
        val markdown = buildNotesMarkdown(listOf(note))
        assertTrue(markdown.contains("# DailyHot 我的笔记"))
        assertTrue(markdown.contains("标签：经济、政策"))
        assertTrue(markdown.contains("这是我的感想"))
    }
}