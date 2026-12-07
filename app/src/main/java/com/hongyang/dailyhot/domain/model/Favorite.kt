package com.hongyang.dailyhot.domain.model

data class Favorite(
    val id: Long,
    val source: HotSource,
    val normalizedTitle: String,
    val title: String,
    val url: String,
    val note: String,
    val favoriteAt: Long,
    val firstListedDate: String,
    val latestListedDate: String,
    val latestHeat: Long,
    val latestRank: Int,
    val aiSummary: String? = null
)