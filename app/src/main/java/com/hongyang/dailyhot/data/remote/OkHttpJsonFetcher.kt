package com.hongyang.dailyhot.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OkHttpJsonFetcher @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : JsonFetcher {
    override suspend fun fetch(url: String, referer: String): JsonElement = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("Accept", "application/json,text/plain,*/*")
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Mobile Safari/537.36"
            )
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw HotSourceException("HTTP ${response.code}")
                }
                val body = response.body?.string() ?: throw HotSourceException("响应体为空")
                json.parseToJsonElement(body)
            }
        } catch (exception: HotSourceException) {
            throw exception
        } catch (exception: Exception) {
            throw HotSourceException(exception.message ?: "网络请求失败", exception)
        }
    }
}