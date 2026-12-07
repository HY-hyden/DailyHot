package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeiboSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.WEIBO

    override suspend fun fetch(): List<HotItem> {
        val root = fetcher.fetch(
            "https://weibo.com/ajax/side/hotSearch",
            "https://weibo.com/"
        ).asObject() ?: throw HotSourceException("微博返回格式异常")
        val entries = root.obj("data")?.array("realtime")
            ?: throw HotSourceException("微博缺少 realtime 数据")
        val date = todayInChina()
        return entries.mapNotNull { element ->
            val entry = element.asObject() ?: return@mapNotNull null
            if (entry.boolean("is_ad")) return@mapNotNull null
            val title = entry.string("note") ?: entry.string("word") ?: return@mapNotNull null
            val rank = entry.int("realpos").takeIf { it > 0 } ?: entry.int("rank").takeIf { it > 0 } ?: return@mapNotNull null
            val word = entry.string("word") ?: title
            val encoded = URLEncoder.encode(word, Charsets.UTF_8.name()).replace("+", "%20")
            createHotItem(
                source = source,
                date = date,
                rank = rank,
                title = title,
                heat = entry.long("num").takeIf { it > 0 } ?: entry.long("raw_hot"),
                url = "https://s.weibo.com/weibo?q=%23$encoded%23"
            )
        }.distinctBy { it.title }.take(12)
    }
}