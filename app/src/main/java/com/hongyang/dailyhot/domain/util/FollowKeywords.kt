package com.hongyang.dailyhot.domain.util

fun matchesFollowedTitle(title: String, keywords: List<String>): Boolean {
    if (keywords.isEmpty()) return false
    val lowerTitle = title.lowercase()
    return keywords.any { keyword ->
        keyword.isNotBlank() && lowerTitle.contains(keyword.trim().lowercase())
    }
}