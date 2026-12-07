package com.hongyang.dailyhot.data.remote

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenAiCompatibleClientTest {
    @Test
    fun chat_sendsOpenAiCompatiblePayloadAndParsesContent() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse().setBody("""{"choices":[{"message":{"content":"测试回答"}}]}""")
        )
        server.start()
        try {
            val client = OpenAiCompatibleClient(OkHttpClient(), Json { ignoreUnknownKeys = true })
            val result = client.chat(
                settings = AiSettings(server.url("/v1/").toString(), "test-model", 0.3, 1200),
                apiKey = "secret",
                messages = listOf(AiChatMessage("user", "今天的 AI 新闻有哪些？"))
            )
            assertEquals("测试回答", result.getOrThrow())
            val request = server.takeRequest()
            assertEquals("Bearer secret", request.getHeader("Authorization"))
            assertEquals("/v1/chat/completions", request.path)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun unauthorizedResponse_isClassified() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":{"message":"invalid key"}}"""))
        server.start()
        try {
            val client = OpenAiCompatibleClient(OkHttpClient(), Json { ignoreUnknownKeys = true })
            val result = client.chat(
                settings = AiSettings(server.url("/v1/").toString(), "test-model", 0.3, 1200),
                apiKey = "bad",
                messages = listOf(AiChatMessage("user", "hello"))
            )
            val error = result.exceptionOrNull() as AiRequestException
            assertEquals(AiErrorType.UNAUTHORIZED, error.type)
        } finally {
            server.shutdown()
        }
    }
}