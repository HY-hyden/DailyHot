package com.hongyang.dailyhot.data.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

data class SearchSource(
    val title: String,
    val url: String,
    val content: String
)

@Singleton
class TavilySearchClient @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun search(
        query: String,
        apiKey: String,
        maxResults: Int = 5
    ): Result<List<SearchSource>> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "请先在设置中填写 Tavily Search API Key" }
            val payload = buildJsonObject {
                put("api_key", apiKey)
                put("query", query)
                put("search_depth", "basic")
                put("include_answer", false)
                put("include_raw_content", true)
                put("max_results", maxResults.coerceIn(1, 10))
            }
            val request = Request.Builder()
                .url("https://api.tavily.com/search")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Tavily 搜索失败 HTTP ${response.code}: ${body.take(300)}")
                }
                val root = json.parseToJsonElement(body).jsonObject
                root["results"]?.jsonArray?.mapNotNull { element ->
                    val item = element.jsonObject
                    val title = item["title"]?.jsonPrimitive?.content?.trim().orEmpty()
                    val url = item["url"]?.jsonPrimitive?.content?.trim().orEmpty()
                    if (title.isBlank() || url.isBlank()) return@mapNotNull null
                    val content = item["raw_content"]?.jsonPrimitive?.content
                        ?.takeIf { it.isNotBlank() }
                        ?: item["content"]?.jsonPrimitive?.content.orEmpty()
                    SearchSource(title, url, content.take(8_000))
                }.orEmpty()
            }
        }
    }

    suspend fun testConnection(apiKey: String): Result<Unit> =
        search("今天的重大新闻", apiKey, 1).map { Unit }
}