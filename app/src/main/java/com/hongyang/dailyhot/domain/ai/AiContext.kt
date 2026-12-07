package com.hongyang.dailyhot.domain.ai

data class AiNewsRef(
    val source: String,
    val rank: Int,
    val title: String,
    val heat: Long,
    val url: String,
    val date: String
)

fun trimContext(
    items: List<AiNewsRef>,
    maxItems: Int = 50,
    maxCharacters: Int = 12_000
): List<AiNewsRef> {
    val selected = mutableListOf<AiNewsRef>()
    var characters = 0
    items.sortedWith(compareBy<AiNewsRef> { it.rank }.thenByDescending { it.heat }).forEach { item ->
        if (selected.size >= maxItems) return@forEach
        val lineLength = item.title.length + item.source.length + item.url.length + 32
        if (characters + lineLength > maxCharacters) return@forEach
        selected += item
        characters += lineLength
    }
    return selected
}

fun buildContextText(items: List<AiNewsRef>): String = buildString {
    items.forEach { item ->
        appendLine("${item.date} | ${item.source} | 排名 ${item.rank} | 热度 ${item.heat} | ${item.title} | ${item.url}")
    }
}