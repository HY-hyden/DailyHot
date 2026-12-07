package com.hongyang.dailyhot.data.local.entity

import kotlinx.serialization.Serializable

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["source", "normalizedTitle"], unique = true)]
)
@Serializable
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val normalizedTitle: String,
    val title: String,
    val url: String,
    val note: String,
    val favoriteAt: Long,
    val firstListedDate: String,
    val latestListedDate: String,
    val latestHeat: Long,
    val latestRank: Int,
    val aiSummary: String?
)