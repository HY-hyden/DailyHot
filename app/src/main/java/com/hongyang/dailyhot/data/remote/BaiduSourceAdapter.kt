package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BaiduSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.BAIDU

    override suspend fun fetch(): List<HotItem> {
        val root = fetcher.fetch(
            "https://top.baidu.com/api/board?platform=wise&tab=realtime",
            "https://top.baidu.com/"
        ).asObject() ?: throw HotSourceException("百度返回格式异常")
        val cards = root.obj("data")?.array("cards") ?: throw HotSourceException("百度缺少 cards 数据")
        val date = todayInChina()
        return cards.flatMap { card ->
            card.asObject()?.array("content")?.flatMap { block ->
                block.asObject()?.array("content")?.toList().orEmpty()
            }.orEmpty()
        }.mapIndexedNotNull { index, element ->
            val entry = element.asObject() ?: return@mapIndexedNotNull null
            if (entry.boolean("isAd") || entry.boolean("is_ad")) return@mapIndexedNotNull null
            val title = entry.string("word") ?: entry.string("query") ?: return@mapIndexedNotNull null
            val rank = entry.int("index").takeIf { it > 0 } ?: (index + 1)
            val url = entry.string("url") ?: "https://www.baidu.com/s?wd=" + URLEncoder.encode(title, Charsets.UTF_8.name())
            createHotItem(
                source = source,
                date = date,
                rank = if (entry.boolean("isTop")) 1 else rank,
                title = title,
                heat = entry.long("hotScore"),
                url = url
            )
        }.distinctBy { it.title }.take(12)
    }
}