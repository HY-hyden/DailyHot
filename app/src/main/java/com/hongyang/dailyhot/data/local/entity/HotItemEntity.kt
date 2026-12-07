package com.hongyang.dailyhot.data.local.entity

import kotlinx.serialization.Serializable

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "hot_items",
    indices = [
        Index(value = ["date", "source", "rank"], unique = true),
        Index(value = ["date", "source", "normalizedTitle"], unique = true),
        Index(value = ["date", "source"])
    ]
)
@Serializable
data class HotItemEntity(
    @PrimaryKey val id: Long,
    val date: String,
    val source: String,
    val rank: Int,
    val title: String,
    val normalizedTitle: String,
    val heat: Long,
    val url: String,
    val fetchedAt: Long,
    val isEntertainment: Boolean,
    val relevanceTags: String
)