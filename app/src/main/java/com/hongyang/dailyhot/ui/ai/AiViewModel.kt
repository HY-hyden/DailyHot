package com.hongyang.dailyhot.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.AiConversationEntity
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.data.repository.AiConversationRepository
import com.hongyang.dailyhot.data.search.SearchSource
import com.hongyang.dailyhot.domain.model.AiContextType
import com.hongyang.dailyhot.domain.usecase.AskAiQuestionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
data class AiUiState(
    val contextType: AiContextType = AiContextType.TODAY,
    val contextDate: String = LocalDate.now(ZoneId.of("Asia/Shanghai")).toString(),
    val question: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val conversations: List<AiConversationEntity> = emptyList(),
    val messages: List<AiMessageEntity> = emptyList(),
    val currentConversationId: String? = null,
    val webSearchEnabled: Boolean = false,
    val sources: List<SearchSource> = emptyList()
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class AiViewModel @Inject constructor(
    private val repository: AiConversationRepository,
    private val askAiQuestion: AskAiQuestionUseCase
) : ViewModel() {
    private val contextType = MutableStateFlow(AiContextType.TODAY)
    private val contextDate = MutableStateFlow(LocalDate.now(ZoneId.of("Asia/Shanghai")).toString())
    private val question = MutableStateFlow("")
    private val sending = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val conversationId = MutableStateFlow<String?>(null)
    private val webSearchEnabled = MutableStateFlow(false)
    private val sources = MutableStateFlow<List<SearchSource>>(emptyList())

    private val messages = conversationId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
    }

    val state: StateFlow<AiUiState> = combine(
        contextType,
        contextDate,
        question,
        sending,
        error
    ) { type, date, text, isSending, messageError ->
        AiUiState(
            contextType = type,
            contextDate = date,
            question = text,
            isSending = isSending,
            error = messageError
        )
    }.let { base ->
        combine(base, webSearchEnabled, sources) { value, searchEnabled, searchSources ->
            value.copy(webSearchEnabled = searchEnabled, sources = searchSources)
        }
    }.let { base ->
        combine(base, repository.observeConversations(), messages, conversationId) { value, conversations, messageList, id ->
            value.copy(conversations = conversations, messages = messageList, currentConversationId = id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiUiState())

    fun selectContext(type: AiContextType) {
        contextType.value = type
    }

    fun updateContextDate(value: String) {
        contextDate.value = value
    }

    fun updateQuestion(value: String) {
        question.value = value
    }

    fun toggleWebSearch() {
        webSearchEnabled.value = !webSearchEnabled.value
    }

    fun send() {
        val text = question.value.trim()
        if (text.isEmpty() || sending.value) return
        viewModelScope.launch {
            sending.value = true
            error.value = null
            var id = conversationId.value
            if (id == null) {
                id = repository.create(text, contextType.value, contextDate.value)
                conversationId.value = id
            }
            repository.append(id, "user", text)
            question.value = ""
            val result = askAiQuestion(
                contextType = contextType.value,
                contextDate = contextDate.value,
                question = text,
                webSearch = webSearchEnabled.value
            )
            result.onSuccess { answer ->
                sources.value = answer.sources
                repository.append(id, "assistant", answer.text)
            }.onFailure {
                error.value = it.message ?: "AI 请求失败"
            }
            sending.value = false
        }
    }

    fun loadConversation(id: String) {
        conversationId.value = id
    }

    fun clearCurrentConversation() {
        val id = conversationId.value ?: return
        viewModelScope.launch {
            repository.delete(id)
            conversationId.value = null
        }
    }

    fun newConversation() {
        conversationId.value = null
        question.value = ""
        error.value = null
    }
}