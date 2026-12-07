package com.hongyang.dailyhot.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.backup.BackupRepository
import com.hongyang.dailyhot.backup.ImportResult
import com.hongyang.dailyhot.data.remote.AiSettings
import com.hongyang.dailyhot.data.remote.OpenAiCompatibleClient
import com.hongyang.dailyhot.data.search.TavilySearchClient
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
    val message: String? = null,
    val searchApiKey: String = "",
    val isTestingSearch: Boolean = false,
    val searchMessage: String? = null,
    val backupPassword: String = "",
    val backupMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val secretStore: SecretStore,
    private val client: OpenAiCompatibleClient,
    private val tavilySearchClient: TavilySearchClient,
    private val backupRepository: BackupRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state

    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            _state.value = SettingsUiState(
                baseUrl = settings.baseUrl,
                apiKey = secretStore.readApiKey().orEmpty(),
                model = settings.model,
                temperature = settings.temperature.toString(),
                maxTokens = settings.maxTokens.toString(),
                searchApiKey = secretStore.readSearchApiKey().orEmpty()
            )
        }
    }

    fun updateBaseUrl(value: String) = _state.updateField { copy(baseUrl = value) }
    fun updateApiKey(value: String) = _state.updateField { copy(apiKey = value) }
    fun updateModel(value: String) = _state.updateField { copy(model = value) }
    fun updateTemperature(value: String) = _state.updateField { copy(temperature = value) }
    fun updateMaxTokens(value: String) = _state.updateField { copy(maxTokens = value) }
    fun updateSearchApiKey(value: String) = _state.updateField { copy(searchApiKey = value) }
    fun updateBackupPassword(value: String) = _state.updateField { copy(backupPassword = value) }

    fun save() {
        viewModelScope.launch {
            val current = _state.value
            val settings = current.toSettings() ?: run {
                _state.updateField { copy(message = "请检查温度和最大 Token 数") }
                return@launch
            }
            settingsRepository.save(settings)
            secretStore.saveApiKey(current.apiKey)
            secretStore.saveSearchApiKey(current.searchApiKey)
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
    fun testSearchConnection() {
        val key = _state.value.searchApiKey
        viewModelScope.launch {
            _state.updateField { copy(isTestingSearch = true, searchMessage = "正在测试搜索…") }
            val result = tavilySearchClient.testConnection(key)
            _state.updateField {
                copy(
                    isTestingSearch = false,
                    searchMessage = result.fold(
                        onSuccess = { "搜索连接成功" },
                        onFailure = { it.message ?: "搜索连接失败" }
                    )
                )
            }
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _state.updateField { copy(backupMessage = "正在导出…") }
            val result = backupRepository.export(uri, _state.value.backupPassword.ifBlank { null })
            _state.updateField {
                copy(
                    backupMessage = result.fold(
                        onSuccess = { "备份已导出，不包含 API Key" },
                        onFailure = { it.message ?: "导出失败" }
                    )
                )
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _state.updateField { copy(backupMessage = "正在导入…") }
            val result = backupRepository.import(uri, _state.value.backupPassword.ifBlank { null })
            _state.updateField {
                copy(
                    backupMessage = when (result) {
                        is ImportResult.Success -> "导入完成：${result.importedSnapshots} 个快照，${result.importedFavorites} 个收藏"
                        is ImportResult.Failure -> result.message
                    }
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