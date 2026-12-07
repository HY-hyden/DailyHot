package com.hongyang.dailyhot.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.usecase.FetchTodayHotlistUseCase
import com.hongyang.dailyhot.domain.usecase.SaveSnapshotUseCase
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
    val normalizedScores: Map<Long, Int> = emptyMap()
) {
    val lastUpdatedAt: Long?
        get() = statuses.maxOfOrNull { it.fetchedAt } ?: items.maxOfOrNull { it.fetchedAt }
}

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository,
    private val fetchTodayHotlist: FetchTodayHotlistUseCase,
    private val saveSnapshot: SaveSnapshotUseCase
) : ViewModel() {
    val date: String = LocalDate.now(ZoneId.of("Asia/Shanghai")).toString()
    private val selectedSource = MutableStateFlow<HotSource?>(null)
    private val refreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    private val content = combine(
        repository.observeItems(date),
        repository.observeStatuses(date),
        selectedSource,
        refreshing,
        error
    ) { items, statuses, source, isRefreshing, message ->
        val limitedItems = limitPerSource(items)
        val scores = normalizedHeatScores(limitedItems)
        val displayItems = if (source == null) {
            sortByNormalizedHeat(limitedItems, scores)
        } else {
            limitedItems.filter { it.source == source.name }.sortedBy { it.rank }
        }
        TodayUiState(
            date = date,
            items = limitedItems,
            statuses = statuses,
            selectedSource = source,
            isRefreshing = isRefreshing,
            error = message,
            displayItems = displayItems,
            normalizedScores = scores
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