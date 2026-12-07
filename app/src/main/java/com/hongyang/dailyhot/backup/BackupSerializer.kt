package com.hongyang.dailyhot.backup

import com.hongyang.dailyhot.data.local.entity.AiConversationEntity
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.data.remote.AiSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 2,
    val createdAt: Long = System.currentTimeMillis(),
    val snapshots: List<DailySnapshotEntity>,
    val hotItems: List<HotItemEntity>,
    val sourceStatuses: List<SourceStatusEntity>,
    val favorites: List<FavoriteEntity>,
    val notes: List<NewsNoteEntity> = emptyList(),
    val conversations: List<AiConversationEntity>,
    val messages: List<AiMessageEntity>,
    val settings: AiSettings,
    val apiKey: String? = null
)

object BackupSerializer {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun encode(payload: BackupPayload): String = json.encodeToString(payload)

    fun decode(value: String): BackupPayload = json.decodeFromString(value)
}