package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotItem
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.normalizeTitle
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

internal fun todayInChina(): String = LocalDate.now(ZoneId.of("Asia/Shanghai")).toString()

internal fun createHotItem(
    source: HotSource,
    date: String,
    rank: Int,
    title: String,
    heat: Long,
    url: String,
    fetchedAt: Long = System.currentTimeMillis()
): HotItem {
    val normalized = normalizeTitle(title)
    val id = UUID.nameUUIDFromBytes(
        "${source.name}|$date|$normalized".toByteArray(StandardCharsets.UTF_8)
    ).let { it.mostSignificantBits xor it.leastSignificantBits }
    return HotItem(
        id = id,
        date = date,
        source = source,
        rank = rank,
        title = title,
        heat = heat,
        url = url,
        fetchedAt = fetchedAt,
        isEntertainment = ContentClassifier.isEntertainment(title),
        relevanceTags = ContentClassifier.relevanceTags(title)
    )
}