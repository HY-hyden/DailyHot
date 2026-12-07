package com.hongyang.dailyhot.ui.reader

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HotSource

object DoubaoLauncher {
    private const val DOUBAO_PACKAGE = "com.larus.nova"

    fun open(context: Context, item: HotItemEntity, question: String): Boolean {
        val text = buildShareText(item, question)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(DOUBAO_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, text)
            false
        } catch (_: SecurityException) {
            copyToClipboard(context, text)
            false
        }
    }

    internal fun buildShareText(item: HotItemEntity, question: String): String {
        val source = HotSource.fromStorage(item.source).displayName
        return buildString {
            appendLine("请阅读下面的新闻，并结合全网资料回答我的问题。")
            appendLine("我的问题：${question.trim()}")
            appendLine()
            appendLine("新闻标题：${item.title}")
            appendLine("来源：$source")
            appendLine("榜单热度：${item.heat}")
            append("链接：${item.url}")
        }
    }

    private fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("DailyHot 新闻", text))
    }
}