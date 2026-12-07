package com.hongyang.dailyhot.ui.reader

import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalVideoLauncherTest {
    @Test
    fun buildsWeiboBrowserTarget() {
        val url = "https://s.weibo.com/weibo?q=%23%E6%B5%8B%E8%AF%95%23"
        val target = ExternalVideoLauncher.buildTarget(url, "测试")!!

        assertEquals("com.sina.weibo", target.packageName)
        assertEquals(url, decodeQueryValue(target.uri, "url"))
    }

    @Test
    fun buildsBaiduBrowserTargetForMobileLinks() {
        val url = "https://m.baidu.com/s?word=test&sa=fyb_news"
        val target = ExternalVideoLauncher.buildTarget(url, "测试")!!

        assertEquals("com.baidu.searchbox", target.packageName)
        assertEquals(url, decodeQueryValue(target.uri, "u"))
    }

    @Test
    fun buildsDouyinSearchTarget() {
        val target = ExternalVideoLauncher.buildTarget(
            "https://www.douyin.com/hot/2785362",
            "新闻话题"
        )!!

        assertEquals("com.ss.android.ugc.aweme", target.packageName)
        assertEquals("新闻话题", decodeQueryValue(target.uri, "keyword"))
    }

    @Test
    fun opensToutiaoLinksInToutiaoPackage() {
        val url = "https://www.toutiao.com/trending/7716441237976256054/"
        val target = ExternalVideoLauncher.buildTarget(url, "测试")!!

        assertEquals("com.ss.android.article.news", target.packageName)
        assertEquals(url, target.uri)
    }

    @Test
    fun buildsBilibiliVideoTarget() {
        val target = ExternalVideoLauncher.buildTarget(
            "https://www.bilibili.com/video/BV1eh1oz7ETt/",
            "测试"
        )!!

        assertEquals("tv.danmaku.bili", target.packageName)
        assertEquals("bilibili://video/BV1eh1oz7ETt", target.uri)
    }

    @Test
    fun buildsThePaperArticleTarget() {
        val target = ExternalVideoLauncher.buildTarget(
            "https://www.thepaper.cn/newsDetail_forward_34641342",
            "测试"
        )!!

        assertEquals("com.wondertek.paper", target.packageName)
        assertEquals(
            "thepapercn://native.app?version=2&contType=0&contId=34641342",
            target.uri
        )
    }

    @Test
    fun ignoresUnknownHosts() {
        assertNull(ExternalVideoLauncher.buildTarget("https://example.com/news", "测试"))
    }

    private fun decodeQueryValue(uri: String, key: String): String {
        val encoded = uri.substringAfter("$key=").substringBefore("&")
        assertTrue(encoded.isNotEmpty())
        return URLDecoder.decode(encoded, StandardCharsets.UTF_8.name())
    }
}