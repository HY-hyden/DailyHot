package com.hongyang.dailyhot.domain.model

import com.hongyang.dailyhot.data.search.SearchSource

data class AiAnswer(
    val text: String,
    val sources: List<SearchSource> = emptyList()
)