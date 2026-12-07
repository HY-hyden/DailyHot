package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.model.SourceStatus
import com.hongyang.dailyhot.domain.model.SourceStatusType
import com.hongyang.dailyhot.domain.usecase.mergeSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test

class SnapshotMergeTest {
    @Test
    fun failedSource_doesNotDeleteExistingSuccessData() {
        val existing = listOf(
            HotItemEntity(1, "2026-12-07", HotSource.WEIBO.name, 1, "已有新闻", "已有新闻", 10, "https://example.com", 1, false, "")
        )
        val result = FetchResult(
            items = emptyList(),
            statuses = listOf(
                SourceStatus(HotSource.WEIBO, SourceStatusType.FAILED, "timeout", 2, 0)
            )
        )

        val merged = mergeSnapshot(
            date = "2026-12-07",
            existingItems = existing,
            existingStatuses = emptyList(),
            result = result
        )

        assertEquals(1, merged.items.size)
        assertEquals(SourceStatusType.FAILED.name, merged.statuses.single().status)
    }

    @Test
    fun successfulSource_replacesOnlyThatSource() {
        val existing = listOf(
            HotItemEntity(1, "2026-12-07", HotSource.WEIBO.name, 1, "微博旧闻", "微博旧闻", 10, "https://a", 1, false, ""),
            HotItemEntity(2, "2026-12-07", HotSource.BAIDU.name, 1, "百度旧闻", "百度旧闻", 10, "https://b", 1, false, "")
        )
        val result = FetchResult(
            items = listOf(
                com.hongyang.dailyhot.domain.model.HotItem(3, "2026-12-07", HotSource.WEIBO, 1, "微博新闻", 20, "https://c", 2, false, emptyList())
            ),
            statuses = listOf(SourceStatus(HotSource.WEIBO, SourceStatusType.SUCCESS, null, 2, 1))
        )

        val merged = mergeSnapshot("2026-12-07", existing, emptyList(), result)

        assertEquals(listOf("微博新闻", "百度旧闻"), merged.items.map { it.title }.sorted())
    }
}