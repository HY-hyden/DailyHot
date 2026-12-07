package com.hongyang.dailyhot.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.remote.AiSettings
import com.hongyang.dailyhot.data.remote.OpenAiCompatibleClient
import com.hongyang.dailyhot.data.security.SecretStore
import com.hongyang.dailyhot.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SettingsUiState(
    val baseUrl: String = "",
    val apiKey: String = "",
    val model: String = "",
    val temperature: String = "0.3",
    val maxTokens: String = "1200",
    val isTesting: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val secretStore: SecretStore,
    private val client: OpenAiCompatibleClient
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state

    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            val key = secretStore.readApiKey().orEmpty()
            _state.value = SettingsUiState(
                baseUrl = settings.baseUrl,
                apiKey = key,
                model = settings.model,
                temperature = settings.temperature.toString(),
                maxTokens = settings.maxTokens.toString()
            )
        }
    }

    fun updateBaseUrl(value: String) = _state.updateField { copy(baseUrl = value) }
    fun updateApiKey(value: String) = _state.updateField { copy(apiKey = value) }
    fun updateModel(value: String) = _state.updateField { copy(model = value) }
    fun updateTemperature(value: String) = _state.updateField { copy(temperature = value) }
    fun updateMaxTokens(value: String) = _state.updateField { copy(maxTokens = value) }

    fun save() {
        viewModelScope.launch {
            val current = _state.value
            val settings = current.toSettings() ?: run {
                _state.updateField { copy(message = "请检查温度和最大 Token 数") }
                return@launch
            }
            settingsRepository.save(settings)
            secretStore.saveApiKey(current.apiKey)
            _state.updateField { copy(message = "设置已保存") }
        }
    }

    fun testConnection() {
        val current = _state.value
        val settings = current.toSettings()
        if (settings == null) {
            _state.updateField { copy(message = "请检查温度和最大 Token 数") }
            return
        }
        viewModelScope.launch {
            _state.updateField { copy(isTesting = true, message = "正在测试连接…") }
            val result = client.testConnection(settings, current.apiKey)
            _state.updateField {
                copy(
                    isTesting = false,
                    message = result.fold(
                        onSuccess = { "连接成功，模型可用" },
                        onFailure = { it.message ?: "连接失败" }
                    )
                )
            }
        }
    }
}

private fun MutableStateFlow<SettingsUiState>.updateField(block: SettingsUiState.() -> SettingsUiState) {
    value = value.block()
}

private fun SettingsUiState.toSettings(): AiSettings? {
    val temperatureValue = temperature.toDoubleOrNull() ?: return null
    val tokenValue = maxTokens.toIntOrNull() ?: return null
    if (temperatureValue !in 0.0..2.0 || tokenValue <= 0) return null
    return AiSettings(
        baseUrl = baseUrl.trim(),
        model = model.trim(),
        temperature = temperatureValue,
        maxTokens = tokenValue
    )
}