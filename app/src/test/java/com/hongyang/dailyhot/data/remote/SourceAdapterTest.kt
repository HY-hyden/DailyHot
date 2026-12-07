package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FixtureJsonFetcher(private val fixtureName: String) : JsonFetcher {
    override suspend fun fetch(url: String, referer: String) = readJsonFixture(fixtureName)
}

private fun readJsonFixture(name: String): kotlinx.serialization.json.JsonElement {
    val text = checkNotNull(
        SourceAdapterTest::class.java.classLoader
            ?.getResource("fixtures/$name")
            ?.readText()
    )
    return kotlinx.serialization.json.Json.parseToJsonElement(text)
}

class SourceAdapterTest {
    @Test
    fun weiboFixture_returnsNormalizedItemsAndFiltersAds() = runTest {
        val items = WeiboSourceAdapter(FixtureJsonFetcher("weibo.json")).fetch()
        assertEquals(HotSource.WEIBO, items.first().source)
        assertEquals(2, items.size)
        assertTrue(items.all { it.url.startsWith("https://") })
    }

    @Test
    fun baiduFixture_filtersAds() = runTest {
        val items = BaiduSourceAdapter(FixtureJsonFetcher("baidu.json")).fetch()
        assertEquals(2, items.size)
        assertTrue(items.none { it.title == "广告" })
    }

    @Test
    fun douyinFixture_returnsItems() = runTest {
        val items = DouyinSourceAdapter(FixtureJsonFetcher("douyin.json")).fetch()
        assertEquals(3, items.size)
        assertEquals("抖音新闻1", items.first().title)
        assertEquals("https://www.douyin.com/hot/101", items.first().url)
    }

    @Test
    fun toutiaoFixture_usesTrendingUrl() = runTest {
        val items = ToutiaoSourceAdapter(FixtureJsonFetcher("toutiao.json")).fetch()
        assertEquals(2, items.size)
        assertEquals("https://www.toutiao.com/trending/1001/", items.first().url)
    }

    @Test
    fun bilibiliFixture_usesViewCountAsHeat() = runTest {
        val items = BilibiliSourceAdapter(FixtureJsonFetcher("bilibili.json")).fetch()
        assertEquals(2, items.size)
        assertEquals(150000, items.first().heat)
    }

    @Test
    fun thePaperFixture_limitsItemsAndBuildsArticleUrl() = runTest {
        val items = ThePaperSourceAdapter(FixtureJsonFetcher("thepaper.json")).fetch()
        assertEquals(HotSource.MAX_ITEMS_PER_SOURCE, items.size)
        assertEquals("澎湃新闻1", items.first().title)
        assertEquals("https://www.thepaper.cn/newsDetail_forward_1001", items.first().url)
        assertEquals(1990, items.first().heat)
    }
}