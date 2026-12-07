package com.hongyang.dailyhot.domain.model

data class HotItem(
    val id: Long,
    val date: String,
    val source: HotSource,
    val rank: Int,
    val title: String,
    val heat: Long,
    val url: String,
    val fetchedAt: Long,
    val isEntertainment: Boolean,
    val relevanceTags: List<String>
)

data class HistoryDateSummary(
    val date: String,
    val itemCount: Int,
    val updatedAt: Long
)
