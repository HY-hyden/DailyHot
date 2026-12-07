package com.hongyang.dailyhot.data.local.entity

import kotlinx.serialization.Serializable

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_conversations")
@Serializable
data class AiConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val contextType: String,
    val contextDate: String?,
    val createdAt: Long,
    val updatedAt: Long
)