package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThePaperSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.THEPAPER

    override suspend fun fetch(): List<HotItem> {
        val root = fetcher.fetch(
            "https://cache.thepaper.cn/contentapi/wwwIndex/rightSidebar",
            "https://www.thepaper.cn/"
        ).asObject() ?: throw HotSourceException("澎湃新闻返回格式异常")
        val entries = root.obj("data")?.array("hotNews")
            ?: throw HotSourceException("澎湃新闻缺少 hotNews 数据")
        val date = todayInChina()
        return entries.mapIndexedNotNull { index, element ->
            val entry = element.asObject() ?: return@mapIndexedNotNull null
            val title = entry.string("name") ?: return@mapIndexedNotNull null
            val contId = entry.string("contId")
                ?: entry.string("originalContId")
                ?: return@mapIndexedNotNull null
            createHotItem(
                source = source,
                date = date,
                rank = index + 1,
                title = title,
                heat = entry.long("praiseTimes").takeIf { it > 0 }
                    ?: entry.long("interactionNum"),
                url = "https://www.thepaper.cn/newsDetail_forward_$contId"
            )
        }.normalizeSourceItems()
    }
}