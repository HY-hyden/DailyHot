package com.hongyang.dailyhot.ui.reader

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubaoLauncherTest {
    @Test
    fun shareTextIncludesUserQuestionAndNewsContext() {
        val item = HotItemEntity(
            id = 1,
            date = "2026-12-07",
            source = "THEPAPER",
            rank = 1,
            title = "测试新闻",
            normalizedTitle = "测试新闻",
            heat = 420,
            url = "https://www.thepaper.cn/newsDetail_forward_1001",
            fetchedAt = 0,
            isEntertainment = false,
            relevanceTags = ""
        )

        val text = DoubaoLauncher.buildShareText(item, "这件事对我有什么影响？")

        assertTrue(text.contains("我的问题：这件事对我有什么影响？"))
        assertTrue(text.contains("新闻标题：测试新闻"))
        assertTrue(text.contains("来源：澎湃新闻"))
        assertTrue(text.contains("链接：https://www.thepaper.cn/newsDetail_forward_1001"))
    }
}