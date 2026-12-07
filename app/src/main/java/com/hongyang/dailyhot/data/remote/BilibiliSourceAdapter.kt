package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BilibiliSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.BILIBILI

    override suspend fun fetch(): List<HotItem> {
        val date = todayInChina()
        val pages = coroutineScope {
            (1..5).map { page ->
                async {
                    fetcher.fetch(
                        "https://api.bilibili.com/x/web-interface/popular?pn=$page&ps=20",
                        "https://www.bilibili.com/"
                    )
                }
            }.awaitAll()
        }
        val entries = pages.flatMap { page ->
            val root = page.asObject() ?: throw HotSourceException("B站返回格式异常")
            root.obj("data")?.array("list")
                ?: throw HotSourceException("B站缺少 list 数据")
        }

        return entries.mapIndexedNotNull { index, element ->
            val entry = element.asObject() ?: return@mapIndexedNotNull null
            val title = entry.string("title") ?: return@mapIndexedNotNull null
            val bvid = entry.string("bvid")
            val url = if (bvid != null) "https://www.bilibili.com/video/$bvid/" else "https://www.bilibili.com/"
            createHotItem(
                source = source,
                date = date,
                rank = index + 1,
                title = title,
                heat = entry.obj("stat")?.long("view") ?: 0L,
                url = url
            )
        }.distinctBy { it.title }
    }
}