package com.hongyang.dailyhot.domain.model

import com.hongyang.dailyhot.data.local.entity.HotItemEntity

data class CrossPlatformHotspot(
    val title: String,
    val items: List<HotItemEntity>,
    val sourceNames: List<String>,
    val score: Int
)