package com.hongyang.dailyhot.domain.model

import com.hongyang.dailyhot.data.local.entity.HotItemEntity

data class HistorySearchResult(
    val source: String,
    val normalizedTitle: String,
    val title: String,
    val latestDate: String,
    val occurrenceCount: Int,
    val bestRank: Int,
    val maxHeat: Long,
    val latestItem: HotItemEntity
)