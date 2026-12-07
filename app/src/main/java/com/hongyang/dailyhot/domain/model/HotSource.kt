package com.hongyang.dailyhot.domain.model

enum class HotSource(val displayName: String) {
    WEIBO("微博"),
    BAIDU("百度"),
    DOUYIN("抖音"),
    TOUTIAO("今日头条"),
    BILIBILI("B站"),
    THEPAPER("澎湃新闻");

    companion object {
        const val MAX_ITEMS_PER_SOURCE = 15

        fun fromStorage(value: String): HotSource = entries.first { it.name == value }
    }
}