package com.hongyang.dailyhot.backup

import com.hongyang.dailyhot.data.local.entity.AiConversationEntity
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.data.remote.AiSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupRoundTripTest {
    @Test
    fun exportThenImport_preservesFavoritesAndSnapshots() {
        val payload = BackupPayload(
            snapshots = listOf(DailySnapshotEntity("2026-12-07", 1, 2, 5, 0)),
            hotItems = listOf(HotItemEntity(1, "2026-12-07", "WEIBO", 1, "测试新闻", "测试新闻", 10, "https://example.com", 2, false, "")),
            sourceStatuses = listOf(SourceStatusEntity("2026-12-07", "WEIBO", "SUCCESS", null, 2, 1)),
            favorites = listOf(FavoriteEntity(1, "WEIBO", "测试新闻", "测试新闻", "https://example.com", "备注", 3, "2026-12-07", "2026-12-07", 10, 1, null)),
            notes = listOf(NewsNoteEntity(1, "WEIBO", "测试新闻", "测试新闻", "https://example.com", "我的感想", "经济|政策", 7, 8, "2026-12-07", 10, 1)),
            conversations = listOf(AiConversationEntity("c1", "测试会话", "TODAY", "2026-12-07", 4, 5)),
            messages = listOf(AiMessageEntity(1, "c1", "user", "问题", 6)),
            settings = AiSettings("https://api.example.com/v1/", "test-model", 0.3, 1200)
        )

        val encoded = BackupSerializer.encode(payload)
        val decoded = BackupSerializer.decode(encoded)

        assertEquals(1, decoded.favorites.size)
        assertEquals(1, decoded.snapshots.size)
        assertEquals(1, decoded.notes.size)
        assertEquals("我的感想", decoded.notes.first().content)
        assertEquals("test-model", decoded.settings.model)
        assertNull(decoded.apiKey)
    }

    @Test
    fun passwordEncryption_roundTrips() {
        val encrypted = BackupCrypto.encrypt("backup-content", "password")
        assertNotNull(encrypted)
        assertEquals("backup-content", BackupCrypto.decrypt(encrypted, "password"))
    }

    @Test
    fun encryptedArchive_roundTrips() {
        val payload = BackupPayload(
            snapshots = emptyList(),
            hotItems = emptyList(),
            sourceStatuses = emptyList(),
            favorites = emptyList(),
            conversations = emptyList(),
            messages = emptyList(),
            settings = AiSettings("https://api.example.com/v1/", "model", 0.3, 1000)
        )
        val output = java.io.ByteArrayOutputStream()
        BackupArchive.write(output, payload, "password")
        val decoded = BackupArchive.read(output.toByteArray().inputStream(), "password")
        assertEquals("model", decoded.settings.model)
    }}