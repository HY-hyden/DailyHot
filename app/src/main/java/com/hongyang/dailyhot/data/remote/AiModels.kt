package com.hongyang.dailyhot.data.remote

import java.io.IOException
import kotlinx.serialization.Serializable

@Serializable
data class AiSettings(
    val baseUrl: String,
    val model: String,
    val temperature: Double,
    val maxTokens: Int
)

data class AiChatMessage(
    val role: String,
    val content: String
)

enum class AiErrorType {
    UNAUTHORIZED,
    NOT_FOUND,
    RATE_LIMITED,
    TIMEOUT,
    SERVER_ERROR,
    BAD_RESPONSE,
    UNKNOWN
}

class AiRequestException(
    val type: AiErrorType,
    message: String,
    cause: Throwable? = null
) : IOException(message, cause)