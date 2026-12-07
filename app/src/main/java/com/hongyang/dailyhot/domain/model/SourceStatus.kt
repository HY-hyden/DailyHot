package com.hongyang.dailyhot.domain.model

enum class SourceStatusType {
    SUCCESS,
    PARTIAL,
    FAILED
}

data class SourceStatus(
    val source: HotSource,
    val status: SourceStatusType,
    val message: String? = null,
    val fetchedAt: Long = System.currentTimeMillis(),
    val itemCount: Int = 0
)

data class FetchResult(
    val items: List<HotItem>,
    val statuses: List<SourceStatus>
)