package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.remote.AiChatMessage
import com.hongyang.dailyhot.data.remote.OpenAiCompatibleClient
import com.hongyang.dailyhot.data.security.SecretStore
import com.hongyang.dailyhot.data.settings.SettingsRepository
import com.hongyang.dailyhot.domain.ai.AiNewsRef
import com.hongyang.dailyhot.domain.ai.buildContextText
import com.hongyang.dailyhot.domain.ai.trimContext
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
    private val client: OpenAiCompatibleClient
) {
    suspend operator fun invoke(
        contextType: AiContextType,
        contextDate: String?,
        question: String
    ): Result<String> {
        val date = contextDate ?: LocalDate.now(ZoneId.of("Asia/Shanghai")).toString()
        val refs = when (contextType) {
            AiContextType.TODAY, AiContextType.HISTORY_DATE -> hotlistRepository.items(date).map {
                AiNewsRef(it.source, it.rank, it.title, it.heat, it.url, it.date)
            }
            AiContextType.FAVORITES -> favoriteRepository.observeFavorites().first().map {
                AiNewsRef(it.source, it.latestRank, it.title, it.latestHeat, it.url, it.latestListedDate)
            }
        }
        if (refs.isEmpty()) {
            return Result.failure(IllegalStateException("当前上下文没有新闻数据"))
        }
        val context = buildContextText(trimContext(refs))
        val settings = settingsRepository.settings.first()
        val apiKey = secretStore.readApiKey().orEmpty()
        return client.chat(
            settings = settings,
            apiKey = apiKey,
            messages = listOf(
                AiChatMessage(
                    "system",
                    "你是新闻榜单分析助手。只能依据下方榜单内容回答，不能编造新闻事实。若上下文没有答案，必须回复“当前上下文没有相关信息”。尽量在回答中引用具体标题和来源。\n\n榜单内容：\n$context"
                ),
                AiChatMessage("user", question)
            )
        )
    }
}