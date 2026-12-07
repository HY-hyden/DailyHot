package com.hongyang.dailyhot.domain.util

import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun parseNoteTags(value: String): List<String> =
    value.split('|').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

fun formatNoteTags(tags: List<String>): String =
    tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString("|")

fun buildNotesMarkdown(notes: List<NewsNoteEntity>): String = buildString {
    appendLine("# DailyHot 我的笔记")
    appendLine()
    notes.sortedByDescending { it.updatedAt }.forEach { note ->
        val date = Instant.ofEpochMilli(note.updatedAt)
            .atZone(ZoneId.of("Asia/Shanghai"))
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        appendLine("## ${note.title}")
        appendLine()
        appendLine("- 来源：${HotSource.fromStorage(note.source).displayName}")
        appendLine("- 更新时间：$date")
        parseNoteTags(note.tags).takeIf { it.isNotEmpty() }?.let {
            appendLine("- 标签：${it.joinToString("、")}")
        }
        appendLine("- 原文：${note.url}")
        appendLine()
        appendLine(note.content)
        appendLine()
    }
}