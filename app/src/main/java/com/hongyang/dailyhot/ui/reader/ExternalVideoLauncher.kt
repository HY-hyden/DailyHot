package com.hongyang.dailyhot.ui.reader

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal data class ExternalLaunchTarget(
    val packageName: String,
    val uri: String
)

object ExternalVideoLauncher {
    private const val WEIBO_PACKAGE = "com.sina.weibo"
    private const val BAIDU_PACKAGE = "com.baidu.searchbox"
    private const val DOUYIN_PACKAGE = "com.ss.android.ugc.aweme"
    private const val TOUTIAO_PACKAGE = "com.ss.android.article.news"
    private const val BILIBILI_PACKAGE = "tv.danmaku.bili"
    private const val THEPAPER_PACKAGE = "com.wondertek.paper"

    fun open(context: Context, url: String, title: String? = null): Boolean {
        val target = buildTarget(url, title) ?: return false
        return try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(target.uri)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    setPackage(target.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    internal fun buildTarget(url: String, title: String? = null): ExternalLaunchTarget? {
        val parsed = runCatching { URI(url) }.getOrNull() ?: return null
        val host = parsed.host?.lowercase()
        return when {
            hostMatches(host, "weibo.com") -> ExternalLaunchTarget(
                packageName = WEIBO_PACKAGE,
                uri = "sinaweibo://browser?url=${encode(url)}"
            )
            hostMatches(host, "baidu.com") -> ExternalLaunchTarget(
                packageName = BAIDU_PACKAGE,
                uri = "bdbox://url?u=${encode(url)}&t=main"
            )
            hostMatches(host, "douyin.com") -> title
                ?.takeIf(String::isNotBlank)
                ?.let { keyword ->
                    ExternalLaunchTarget(
                        packageName = DOUYIN_PACKAGE,
                        uri = "snssdk1128://search?keyword=${encode(keyword)}"
                    )
                }
            hostMatches(host, "toutiao.com") -> url
                .takeIf(::isHttpUrl)
                ?.let { ExternalLaunchTarget(TOUTIAO_PACKAGE, it) }
            hostMatches(host, "bilibili.com") -> bilibiliTarget(parsed, url)
            hostMatches(host, "thepaper.cn") -> thePaperTarget(parsed)
            else -> null
        }
    }

    private fun bilibiliTarget(uri: URI, originalUrl: String): ExternalLaunchTarget? {
        val videoId = Regex("/video/([^/?#]+)").find(uri.path.orEmpty())?.groupValues?.getOrNull(1)
        return when {
            !videoId.isNullOrBlank() -> ExternalLaunchTarget(
                packageName = BILIBILI_PACKAGE,
                uri = "bilibili://video/$videoId"
            )
            isHttpUrl(originalUrl) -> ExternalLaunchTarget(BILIBILI_PACKAGE, originalUrl)
            else -> null
        }
    }

    private fun thePaperTarget(uri: URI): ExternalLaunchTarget? {
        val path = uri.path.orEmpty()
        val contId = Regex("newsDetail_forward_(\\d+)")
            .find(path)
            ?.groupValues
            ?.getOrNull(1)
            ?: path.split('/').lastOrNull { it.isNotBlank() && it.all(Char::isDigit) }
            ?: return null
        return ExternalLaunchTarget(
            packageName = THEPAPER_PACKAGE,
            uri = "thepapercn://native.app?version=2&contType=0&contId=$contId"
        )
    }

    private fun hostMatches(host: String?, domain: String): Boolean =
        host == domain || host?.endsWith(".$domain") == true

    private fun isHttpUrl(url: String): Boolean =
        url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
}
