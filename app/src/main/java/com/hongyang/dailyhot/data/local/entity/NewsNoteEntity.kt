package com.hongyang.dailyhot.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "news_notes",
    indices = [
        Index(value = ["source", "normalizedTitle"], unique = true),
        Index(value = ["updatedAt"])
    ]
)
@Serializable
data class NewsNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val normalizedTitle: String,
    val title: String,
    val url: String,
    val content: String,
    val tags: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val lastListedDate: String,
    val lastHeat: Long,
    val lastRank: Int
)