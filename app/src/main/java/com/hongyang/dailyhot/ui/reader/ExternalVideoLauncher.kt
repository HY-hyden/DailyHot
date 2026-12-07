package com.hongyang.dailyhot.ui.reader

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalVideoLauncher {
    private const val BILIBILI_PACKAGE = "tv.danmaku.bili"
    private const val DOUYIN_PACKAGE = "com.ss.android.ugc.aweme"

    fun open(context: Context, url: String, title: String? = null): Boolean {
        val uri = Uri.parse(url)
        val target = when {
            uri.host?.endsWith("bilibili.com") == true -> bilibiliIntent(uri)
            uri.host?.endsWith("douyin.com") == true -> douyinIntent(title)
            else -> null
        } ?: return false

        return try {
            context.startActivity(
                Intent(target).apply {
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

    private fun bilibiliIntent(uri: Uri): Intent? {
        val segments = uri.pathSegments
        val videoIndex = segments.indexOf("video")
        val videoId = segments.getOrNull(videoIndex + 1)
        if (videoIndex < 0 || videoId.isNullOrBlank()) return null
        return Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bilibili://video/$videoId")
        ).setPackage(BILIBILI_PACKAGE)
    }

    private fun douyinIntent(title: String?): Intent? {
        if (title.isNullOrBlank()) return null
        return Intent(
            Intent.ACTION_VIEW,
            Uri.parse("snssdk1128://search?keyword=${Uri.encode(title)}")
        ).setPackage(DOUYIN_PACKAGE)
    }
}