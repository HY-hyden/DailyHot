package com.hongyang.dailyhot.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.data.settings.FollowKeywordRepository
import com.hongyang.dailyhot.domain.model.CrossPlatformHotspot
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.usecase.FetchTodayHotlistUseCase
import com.hongyang.dailyhot.domain.usecase.SaveSnapshotUseCase
import com.hongyang.dailyhot.domain.usecase.clusterCrossPlatformHotspots
import com.hongyang.dailyhot.domain.util.matchesFollowedTitle
import com.hongyang.dailyhot.ui.ranking.limitPerSource
import com.hongyang.dailyhot.ui.ranking.normalizedHeatScores
import com.hongyang.dailyhot.ui.ranking.sortByNormalizedHeat
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val date: String,
    val items: List<HotItemEntity> = emptyList(),
    val statuses: List<SourceStatusEntity> = emptyList(),
    val selectedSource: HotSource? = null,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val favoriteKeys: Set<Pair<String, String>> = emptySet(),
    val displayItems: List<HotItemEntity> = emptyList(),
    val normalizedScores: Map<Long, Int> = emptyMap(),
    val followedKeywords: List<String> = emptyList(),
    val onlyFollowed: Boolean = false,
    val followedCount: Int = 0,
    val showCrossPlatform: Boolean = false,
    val crossPlatformHotspots: List<CrossPlatformHotspot> = emptyList()
) {
    val lastUpdatedAt: Long?
        get() = statuses.maxOfOrNull { it.fetchedAt } ?: items.maxOfOrNull { it.fetchedAt }
}

private data class FeedPreferences(
    val keywords: List<String>,
    val onlyFollowed: Boolean,
    val showCrossPlatform: Boolean
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository,
    private val fetchTodayHotlist: FetchTodayHotlistUseCase,
    private val saveSnapshot: SaveSnapshotUseCase,
    followKeywordRepository: FollowKeywordRepository
) : ViewModel() {
    val date: String = LocalDate.now(ZoneId.of("Asia/Shanghai")).toString()
    private val selectedSource = MutableStateFlow<HotSource?>(null)
    private val refreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val onlyFollowed = MutableStateFlow(false)
    private val showCrossPlatform = MutableStateFlow(false)

    private val feedPreferences = combine(
        followKeywordRepository.keywords,
        onlyFollowed,
        showCrossPlatform
    ) { keywords, only, crossPlatform -> FeedPreferences(keywords, only, crossPlatform) }

    private val baseContent = combine(
        repository.observeItems(date),
        repository.observeStatuses(date)
    ) { items, statuses -> items to statuses }

    private val content = combine(
        baseContent,
        selectedSource,
        refreshing,
        error,
        feedPreferences
    ) { (items, statuses), source, isRefreshing, message, follow ->
        val limitedItems = limitPerSource(items)
        val followedItems = if (follow.onlyFollowed) {
            limitedItems.filter { matchesFollowedTitle(it.title, follow.keywords) }
        } else {
            limitedItems
        }
        val scores = normalizedHeatScores(followedItems)
        val hotspots = clusterCrossPlatformHotspots(followedItems, scores)
        val displayItems = if (source == null) {
            sortByNormalizedHeat(followedItems, scores)
        } else {
            followedItems.filter { it.source == source.name }.sortedBy { it.rank }
        }
        TodayUiState(
            date = date,
            items = limitedItems,
            statuses = statuses,
            selectedSource = source,
            isRefreshing = isRefreshing,
            error = message,
            displayItems = displayItems,
            normalizedScores = scores,
            followedKeywords = follow.keywords,
            onlyFollowed = follow.onlyFollowed,
            followedCount = limitedItems.count { matchesFollowedTitle(it.title, follow.keywords) },
            showCrossPlatform = follow.showCrossPlatform,
            crossPlatformHotspots = hotspots
        )
    }

    val state: StateFlow<TodayUiState> = combine(
        content,
        favoriteRepository.observeFavorites().map { favorites ->
            favorites.map { it.source to it.normalizedTitle }.toSet()
        }
    ) { value, favoriteKeys -> value.copy(favoriteKeys = favoriteKeys) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState(date)
        )

    init {
        viewModelScope.launch {
            if (repository.snapshot(date) == null) refresh()
        }
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
        if (source != null) showCrossPlatform.value = false
    }

    fun toggleOnlyFollowed() {
        onlyFollowed.value = !onlyFollowed.value
    }

    fun toggleCrossPlatform() {
        showCrossPlatform.value = !showCrossPlatform.value
        if (showCrossPlatform.value) selectedSource.value = null
    }

    fun toggleFavorite(item: HotItemEntity) {
        viewModelScope.launch { favoriteRepository.toggle(item) }
    }

    fun refresh() {
        if (refreshing.value) return
        viewModelScope.launch {
            refreshing.value = true
            error.value = null
            runCatching {
                saveSnapshot(fetchTodayHotlist())
            }.onFailure {
                error.value = it.message ?: "刷新失败"
            }
            refreshing.value = false
        }
    }
}