package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DouyinSourceAdapter @Inject constructor(
    private val fetcher: JsonFetcher
) : HotSourceAdapter {
    override val source = HotSource.DOUYIN

    override suspend fun fetch(): List<HotItem> {
        val root = fetcher.fetch(
            "https://www.douyin.com/aweme/v1/web/hot/search/list/",
            "https://www.douyin.com/"
        ).asObject() ?: throw HotSourceException("抖音返回格式异常")
        val entries = root.obj("data")?.array("word_list")
            ?: throw HotSourceException("抖音缺少 word_list 数据")
        val date = todayInChina()
        return entries.mapNotNull { element ->
            val entry = element.asObject() ?: return@mapNotNull null
            val title = entry.string("word") ?: return@mapNotNull null
            val rank = entry.int("position").takeIf { it > 0 } ?: return@mapNotNull null
            val sentenceId = entry.string("sentence_id")
            val fallbackWord = URLEncoder.encode(title, Charsets.UTF_8.name()).replace("+", "%20")
            createHotItem(
                source = source,
                date = date,
                rank = rank,
                title = title,
                heat = entry.long("hot_value"),
                url = sentenceId?.let { "https://www.douyin.com/hot/$it" }
                    ?: "https://www.douyin.com/search/$fallbackWord"
            )
        }.distinctBy { it.title }.take(12)
    }
}