package com.hongyang.dailyhot.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAiCompatibleClient @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun testConnection(settings: AiSettings, apiKey: String): Result<Unit> = chat(
        settings = settings,
        apiKey = apiKey,
        messages = listOf(AiChatMessage("user", "请只回复 OK"))
    ).map { Unit }

    suspend fun summarize(
        settings: AiSettings,
        apiKey: String,
        context: String,
        title: String,
        source: String,
        heat: Long
    ): Result<String> = chat(
        settings = settings,
        apiKey = apiKey,
        messages = listOf(
            AiChatMessage(
                role = "system",
                content = "你是新闻摘要助手。只能依据用户提供的榜单与正文信息作答，不能编造事实。输出简体中文，先给2-4句摘要，再给一句“为什么值得关注”。如果只有标题信息，必须注明“仅基于榜单标题与热度”。"
            ),
            AiChatMessage(
                role = "user",
                content = "标题：$title\n来源：$source\n热度：$heat\n可用内容：\n$context"
            )
        )
    )

    suspend fun chat(
        settings: AiSettings,
        apiKey: String,
        messages: List<AiChatMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (apiKey.isBlank()) {
                throw AiRequestException(AiErrorType.UNAUTHORIZED, "请先填写 API Key")
            }
            val endpoint = chatEndpoint(settings.baseUrl)
            val payload = buildJsonObject {
                put("model", settings.model)
                put("temperature", settings.temperature)
                put("max_tokens", settings.maxTokens)
                put("messages", buildJsonArray {
                    messages.forEach { message ->
                        add(buildJsonObject {
                            put("role", message.role)
                            put("content", message.content)
                        })
                    }
                })
            }
            val request = Request.Builder()
                .url(endpoint)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw response.toAiException(body)
                    }
                    parseContent(body)
                }
            } catch (exception: AiRequestException) {
                throw exception
            } catch (exception: SocketTimeoutException) {
                throw AiRequestException(AiErrorType.TIMEOUT, "请求超时，请检查网络或服务商状态", exception)
            } catch (exception: Exception) {
                throw AiRequestException(AiErrorType.UNKNOWN, exception.message ?: "AI 请求失败", exception)
            }
        }
    }

    private fun chatEndpoint(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        if (trimmed.isEmpty()) {
            throw AiRequestException(AiErrorType.BAD_RESPONSE, "请先填写 API Base URL")
        }
        return if (trimmed.endsWith("/chat/completions")) {
            trimmed
        } else {
            trimmed.trimEnd('/') + "/chat/completions"
        }
    }

    private fun parseContent(body: String): String {
        val root = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
            ?: throw AiRequestException(AiErrorType.BAD_RESPONSE, "AI 返回内容不是有效 JSON")
        val choices = root["choices"] as? JsonArray
            ?: throw AiRequestException(AiErrorType.BAD_RESPONSE, "AI 返回中缺少 choices")
        val first = choices.firstOrNull()?.jsonObject
            ?: throw AiRequestException(AiErrorType.BAD_RESPONSE, "AI 未返回任何结果")
        val message = first["message"]?.jsonObject
            ?: throw AiRequestException(AiErrorType.BAD_RESPONSE, "AI 返回中缺少 message")
        return message["content"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
            ?: throw AiRequestException(AiErrorType.BAD_RESPONSE, "AI 未返回文本内容")
    }

    private fun okhttp3.Response.toAiException(body: String): AiRequestException {
        val message = runCatching {
            json.parseToJsonElement(body).jsonObject["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content
        }.getOrNull().orEmpty()
        val detail = message.ifBlank { "HTTP $code" }
        return when (code) {
            401, 403 -> AiRequestException(AiErrorType.UNAUTHORIZED, "API Key 或权限错误：$detail")
            404 -> AiRequestException(AiErrorType.NOT_FOUND, "Base URL 或模型名称可能错误：$detail")
            429 -> AiRequestException(AiErrorType.RATE_LIMITED, "请求限流或额度不足：$detail")
            in 500..599 -> AiRequestException(AiErrorType.SERVER_ERROR, "AI 服务商异常：$detail")
            else -> AiRequestException(AiErrorType.UNKNOWN, detail)
        }
    }
}