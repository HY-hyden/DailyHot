package com.hongyang.dailyhot.data.local.entity

import kotlinx.serialization.Serializable

import androidx.room.Entity

@Entity(tableName = "source_statuses", primaryKeys = ["date", "source"])
@Serializable
data class SourceStatusEntity(
    val date: String,
    val source: String,
    val status: String,
    val errorMessage: String?,
    val fetchedAt: Long,
    val itemCount: Int
)