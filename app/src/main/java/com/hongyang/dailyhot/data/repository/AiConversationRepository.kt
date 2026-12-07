package com.hongyang.dailyhot.data.repository

import com.hongyang.dailyhot.data.local.dao.AiDao
import com.hongyang.dailyhot.data.local.entity.AiConversationEntity
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.domain.model.AiContextType
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AiConversationRepository @Inject constructor(
    private val dao: AiDao
) {
    fun observeConversations(): Flow<List<AiConversationEntity>> = dao.observeConversations()

    fun observeMessages(conversationId: String): Flow<List<AiMessageEntity>> = dao.observeMessages(conversationId)

    suspend fun create(
        title: String,
        contextType: AiContextType,
        contextDate: String?
    ): String {
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.upsertConversation(
            AiConversationEntity(
                id = id,
                title = title.take(24),
                contextType = contextType.name,
                contextDate = contextDate,
                createdAt = now,
                updatedAt = now
            )
        )
        return id
    }

    suspend fun append(conversationId: String, role: String, content: String) {
        dao.insertMessage(
            AiMessageEntity(
                conversationId = conversationId,
                role = role,
                content = content,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(conversationId: String) = dao.deleteConversation(conversationId)

    suspend fun clearAll() = dao.clearConversations()
}