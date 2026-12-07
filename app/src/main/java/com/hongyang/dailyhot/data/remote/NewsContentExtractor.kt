package com.hongyang.dailyhot.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsContentExtractor @Inject constructor() {
    suspend fun extract(url: String): String = withContext(Dispatchers.IO) {
        runCatching {
            val document = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36")
                .timeout(15_000)
                .get()
            val article = document.select("article, main, [role=main]").text().ifBlank {
                document.select("p").joinToString("\n") { it.text() }
            }
            article.take(12_000)
        }.getOrDefault("")
    }
}