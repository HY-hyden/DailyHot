package com.hongyang.dailyhot.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.backup.BackupRepository
import com.hongyang.dailyhot.backup.ImportResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val backupPassword: String = "",
    val backupMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state

    fun updateBackupPassword(value: String) {
        _state.value = _state.value.copy(backupPassword = value)
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(backupMessage = "正在导出…")
            val result = backupRepository.export(uri, _state.value.backupPassword.ifBlank { null })
            _state.value = _state.value.copy(
                backupMessage = result.fold(
                    onSuccess = { "备份已导出，包含历史、收藏和笔记" },
                    onFailure = { it.message ?: "导出失败" }
                )
            )
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(backupMessage = "正在导入…")
            val result = backupRepository.import(uri, _state.value.backupPassword.ifBlank { null })
            _state.value = _state.value.copy(
                backupMessage = when (result) {
                    is ImportResult.Success ->
                        "导入完成：${result.importedSnapshots} 个快照，${result.importedFavorites} 个收藏，${result.importedNotes} 条笔记"
                    is ImportResult.Failure -> result.message
                }
            )
        }
    }
}