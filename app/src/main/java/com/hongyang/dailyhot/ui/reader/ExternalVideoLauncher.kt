package com.hongyang.dailyhot.ui.reader

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalVideoLauncher {
    private const val BILIBILI_PACKAGE = "tv.danmaku.bili"
    private const val DOUYIN_PACKAGE = "com.ss.android.ugc.aweme"

    fun open(context: Context, url: String): Boolean {
        val uri = Uri.parse(url)
        val target = when {
            uri.host?.endsWith("bilibili.com") == true -> bilibiliIntent(uri)
            uri.host?.endsWith("douyin.com") == true -> douyinIntent(uri)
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

    private fun douyinIntent(uri: Uri): Intent {
        val encodedUrl = Uri.encode(uri.toString())
        return Intent(
            Intent.ACTION_VIEW,
            Uri.parse("snssdk1128://webview?url=$encodedUrl")
        ).setPackage(DOUYIN_PACKAGE)
    }
}