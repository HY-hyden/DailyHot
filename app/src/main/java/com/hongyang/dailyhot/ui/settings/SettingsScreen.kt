package com.hongyang.dailyhot.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.ui.components.NativeTextField
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let(viewModel::exportBackup) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importBackup) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("设置") })
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("本地备份与迁移", style = MaterialTheme.typography.titleLarge)
            Text(
                "备份包含历史榜单、收藏、感想和笔记，不包含任何 API Key。",
                style = MaterialTheme.typography.bodySmall
            )
            NativeTextField(
                value = state.backupPassword,
                onValueChange = viewModel::updateBackupPassword,
                label = "备份密码（可选）",
                password = true
            )
            Button(
                onClick = { exportLauncher.launch("DailyHot-backup-${LocalDate.now()}.zip") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("导出备份")
            }
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("导入备份")
            }
            state.backupMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "所有热榜、收藏和感想均保存在本机，不会上传到自建服务器。",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}