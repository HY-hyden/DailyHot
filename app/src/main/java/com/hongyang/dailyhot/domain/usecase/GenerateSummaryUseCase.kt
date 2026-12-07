package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.remote.NewsContentExtractor
import com.hongyang.dailyhot.data.remote.OpenAiCompatibleClient
import com.hongyang.dailyhot.data.security.SecretStore
import com.hongyang.dailyhot.data.settings.SettingsRepository
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.util.normalizeTitle
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class GenerateSummaryUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val secretStore: SecretStore,
    private val client: OpenAiCompatibleClient,
    private val extractor: NewsContentExtractor,
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(item: HotItemEntity): Result<String> {
        val settings = settingsRepository.settings.first()
        val apiKey = secretStore.readApiKey().orEmpty()
        val body = extractor.extract(item.url)
        val context = body.ifBlank { "（无法读取正文，仅使用榜单标题、来源和热度）" }
        return client.summarize(
            settings = settings,
            apiKey = apiKey,
            context = context,
            title = item.title,
            source = HotSource.fromStorage(item.source).displayName,
            heat = item.heat
        ).onSuccess { summary ->
            favoriteRepository.find(item.source, normalizeTitle(item.title))
                ?.let { favoriteRepository.setSummary(it.id, summary) }
        }
    }
}