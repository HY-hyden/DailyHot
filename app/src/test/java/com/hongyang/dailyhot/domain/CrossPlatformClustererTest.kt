package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.usecase.clusterCrossPlatformHotspots
import org.junit.Assert.assertEquals
import org.junit.Test

class CrossPlatformClustererTest {
    @Test
    fun groupsSimilarStoriesFromDifferentSources() {
        val items = listOf(
            item(1, "WEIBO", "某公司发布新款人工智能芯片"),
            item(2, "BAIDU", "某公司发布新款AI芯片"),
            item(3, "DOUYIN", "新款人工智能芯片正式发布"),
            item(4, "TOUTIAO", "今日天气晴朗")
        )
        val scores = items.associate { it.id to 80 }

        val hotspots = clusterCrossPlatformHotspots(items, scores)

        assertEquals(1, hotspots.size)
        assertEquals(3, hotspots.first().sourceNames.size)
    }

    private fun item(id: Long, source: String, title: String) = HotItemEntity(
        id = id,
        date = "2026-12-07",
        source = source,
        rank = id.toInt(),
        title = title,
        normalizedTitle = title,
        heat = 100,
        url = "https://example.com/$id",
        fetchedAt = id,
        isEntertainment = false,
        relevanceTags = ""
    )
}