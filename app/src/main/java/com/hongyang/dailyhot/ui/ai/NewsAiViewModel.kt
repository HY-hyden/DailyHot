package com.hongyang.dailyhot.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.AiContextType
import com.hongyang.dailyhot.data.search.SearchSource
import com.hongyang.dailyhot.domain.usecase.AskAiQuestionUseCase
import com.hongyang.dailyhot.domain.usecase.GenerateSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class NewsAiMode {
    SUMMARY,
    ASK
}

data class NewsAiUiState(
    val item: HotItemEntity? = null,
    val mode: NewsAiMode? = null,
    val question: String = "",
    val answer: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val webSearchEnabled: Boolean = false,
    val sources: List<SearchSource> = emptyList()
)

@HiltViewModel
class NewsAiViewModel @Inject constructor(
    private val generateSummary: GenerateSummaryUseCase,
    private val askAiQuestion: AskAiQuestionUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(NewsAiUiState())
    val state: StateFlow<NewsAiUiState> = _state

    fun summarize(item: HotItemEntity) {
        _state.value = NewsAiUiState(item = item, mode = NewsAiMode.SUMMARY, isLoading = true)
        viewModelScope.launch {
            generateSummary(item).fold(
                onSuccess = { answer -> _state.value = _state.value.copy(answer = answer, isLoading = false) },
                onFailure = { error -> _state.value = _state.value.copy(error = error.message, isLoading = false) }
            )
        }
    }

    fun openAsk(item: HotItemEntity) {
        _state.value = NewsAiUiState(item = item, mode = NewsAiMode.ASK)
    }

    fun toggleWebSearch() {
        _state.value = _state.value.copy(webSearchEnabled = !_state.value.webSearchEnabled)
    }

    fun updateQuestion(value: String) {
        _state.value = _state.value.copy(question = value)
    }

    fun ask() {
        val current = _state.value
        val item = current.item ?: return
        val question = current.question.trim()
        if (question.isEmpty() || current.isLoading) return
        _state.value = current.copy(isLoading = true, error = null, answer = null)
        viewModelScope.launch {
            askAiQuestion(
                contextType = AiContextType.HISTORY_DATE,
                contextDate = item.date,
                question = question,
                webSearch = current.webSearchEnabled,
                focusTitle = item.title
            ).fold(
                onSuccess = { answer ->
                    _state.value = _state.value.copy(
                        answer = answer.text,
                        sources = answer.sources,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _state.value = _state.value.copy(error = error.message, isLoading = false)
                }
            )
        }
    }

    fun dismiss() {
        _state.value = NewsAiUiState()
    }
}