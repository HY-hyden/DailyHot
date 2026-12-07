package com.hongyang.dailyhot.domain.model

enum class AiContextType {
    TODAY,
    HISTORY_DATE,
    FAVORITES
}

data class AiConversation(
    val id: String,
    val title: String,
    val contextType: AiContextType,
    val contextDate: String?,
    val createdAt: Long,
    val updatedAt: Long
)

data class AiMessage(
    val id: Long,
    val conversationId: String,
    val role: String,
    val content: String,
    val createdAt: Long
)