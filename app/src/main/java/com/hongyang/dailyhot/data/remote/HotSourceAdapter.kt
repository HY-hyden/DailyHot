package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.normalizeTitle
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

internal fun List<HotItem>.normalizeSourceItems(): List<HotItem> =
    distinctBy { normalizeTitle(it.title) }
        .take(HotSource.MAX_ITEMS_PER_SOURCE)
        .mapIndexed { index, item -> item.copy(rank = index + 1) }
