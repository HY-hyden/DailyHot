package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import kotlinx.serialization.json.JsonElement
import java.io.IOException

interface HotSourceAdapter {
    val source: HotSource
    suspend fun fetch(): List<HotItem>
}

fun interface JsonFetcher {
    suspend fun fetch(url: String, referer: String): JsonElement
}

class HotSourceException(message: String, cause: Throwable? = null) : IOException(message, cause)