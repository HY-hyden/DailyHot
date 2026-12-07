package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.remote.AiChatMessage
import com.hongyang.dailyhot.data.remote.OpenAiCompatibleClient
import com.hongyang.dailyhot.data.search.SearchSource
import com.hongyang.dailyhot.data.search.TavilySearchClient
import com.hongyang.dailyhot.data.security.SecretStore
import com.hongyang.dailyhot.data.settings.SettingsRepository
import com.hongyang.dailyhot.domain.ai.AiNewsRef
import com.hongyang.dailyhot.domain.ai.buildContextText
import com.hongyang.dailyhot.domain.ai.trimContext
import com.hongyang.dailyhot.domain.model.AiAnswer
import com.hongyang.dailyhot.domain.model.AiContextType
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AskAiQuestionUseCase @Inject constructor(
    private val hotlistRepository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository,
    private val settingsRepository: SettingsRepository,
    private val secretStore: SecretStore,
    private val client: OpenAiCompatibleClient,
    private val tavilySearchClient: TavilySearchClient
) {
    suspend operator fun invoke(
        contextType: AiContextType,
        contextDate: String?,
        question: String,
        webSearch: Boolean = false,
        focusTitle: String? = null
    ): Result<AiAnswer> {
        val date = contextDate ?: LocalDate.now(ZoneId.of("Asia/Shanghai")).toString()
        val refs = when (contextType) {
            AiContextType.TODAY, AiContextType.HISTORY_DATE -> hotlistRepository.items(date).map {
                AiNewsRef(it.source, it.rank, it.title, it.heat, it.url, it.date)
            }
            AiContextType.FAVORITES -> favoriteRepository.observeFavorites().first().map {
                AiNewsRef(it.source, it.latestRank, it.title, it.latestHeat, it.url, it.latestListedDate)
            }
        }
        if (refs.isEmpty() && !webSearch) {
            return Result.failure(IllegalStateException("当前上下文没有新闻数据"))
        }

        val sources = if (webSearch) {
            val searchKey = secretStore.readSearchApiKey().orEmpty()
            val query = listOfNotNull(focusTitle?.takeIf { it.isNotBlank() }, question)
                .joinToString(" ")
            tavilySearchClient.search(query, searchKey, maxResults = 5)
                .getOrElse { return Result.failure(it) }
        } else {
            emptyList()
        }
        if (refs.isEmpty() && sources.isEmpty()) {
            return Result.failure(IllegalStateException("联网搜索没有返回可用资料"))
        }

        val hotlistContext = buildContextText(trimContext(refs))
        val webContext = buildWebContext(sources)
        val settings = settingsRepository.settings.first()
        val apiKey = secretStore.readApiKey().orEmpty()
        val systemPrompt = buildString {
            append("你是新闻分析助手。必须基于提供的资料回答，不能编造事实。")
            if (webSearch) {
                append("本轮允许使用全网搜索结果；回答末尾必须列出使用到的来源标题和链接。")
            } else {
                append("本轮只能依据榜单上下文回答；找不到依据时回复“当前上下文没有相关信息”。")
            }
            if (hotlistContext.isNotBlank()) append("\n\n榜单内容：\n").append(hotlistContext)
            if (webContext.isNotBlank()) append("\n\n全网搜索资料：\n").append(webContext)
        }
        return client.chat(
            settings = settings,
            apiKey = apiKey,
            messages = listOf(
                AiChatMessage("system", systemPrompt),
                AiChatMessage("user", question)
            )
        ).map { AiAnswer(text = it, sources = sources) }
    }

    private fun buildWebContext(sources: List<SearchSource>): String = buildString {
        sources.forEachIndexed { index, source ->
            appendLine("[${index + 1}] ${source.title}")
            appendLine("URL: ${source.url}")
            appendLine(source.content.take(4_000))
            appendLine()
        }
    }
}