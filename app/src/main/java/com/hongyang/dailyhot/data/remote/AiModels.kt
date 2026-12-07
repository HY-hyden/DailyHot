package com.hongyang.dailyhot.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class AiSettings(
    val baseUrl: String = "",
    val model: String = "",
    val temperature: Double = 0.3,
    val maxTokens: Int = 1200
)