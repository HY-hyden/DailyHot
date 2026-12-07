package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BilibiliSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.BILIBILI

    override suspend fun fetch(): List<HotItem> {
        val date = todayInChina()
        val entries = buildList {
            for (page in 1..5) {
                val root = fetcher.fetch(
                    "https://api.bilibili.com/x/web-interface/popular?pn=$page&ps=20",
                    "https://www.bilibili.com/"
                ).asObject() ?: throw HotSourceException("B站返回格式异常")
                val pageItems = root.obj("data")?.array("list")
                    ?: throw HotSourceException("B站缺少 list 数据")
                addAll(pageItems)
                if (pageItems.isEmpty()) break
            }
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