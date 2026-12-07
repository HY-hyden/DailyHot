package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToutiaoSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.TOUTIAO

    override suspend fun fetch(): List<HotItem> {
        val root = fetcher.fetch(
            "https://www.toutiao.com/hot-event/hot-board/?origin=toutiao_pc",
            "https://www.toutiao.com/"
        ).asObject() ?: throw HotSourceException("今日头条返回格式异常")
        val entries = root.array("data") ?: throw HotSourceException("今日头条缺少 data 数据")
        val date = todayInChina()
        return entries.mapIndexedNotNull { index, element ->
            val entry = element.asObject() ?: return@mapIndexedNotNull null
            val title = entry.string("Title") ?: entry.string("QueryWord") ?: return@mapIndexedNotNull null
            val clusterId = entry.string("ClusterIdStr") ?: entry.string("ClusterId")
            val url = clusterId?.let { "https://www.toutiao.com/trending/$it/" }
                ?: entry.string("Url")
                ?: return@mapIndexedNotNull null
            createHotItem(
                source = source,
                date = date,
                rank = index + 1,
                title = title,
                heat = entry.long("HotValue"),
                url = url
            )
        }.distinctBy { it.title }.take(12)
    }
}