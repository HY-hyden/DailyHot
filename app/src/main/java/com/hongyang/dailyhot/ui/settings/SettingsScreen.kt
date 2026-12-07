package com.hongyang.dailyhot.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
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
            Text("关注关键词", style = MaterialTheme.typography.titleLarge)
            Text(
                "热榜标题包含这些词时会标记为“关注”，也可以只查看关注内容。",
                style = MaterialTheme.typography.bodySmall
            )
            NativeTextField(
                value = state.newKeyword,
                onValueChange = viewModel::updateNewKeyword,
                label = "添加关键词"
            )
            Button(
                onClick = viewModel::addKeyword,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.newKeyword.isNotBlank()
            ) {
                Text("添加关注词")
            }
            state.keywords.forEach { keyword ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(keyword, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { viewModel.removeKeyword(keyword) }) {
                        Text("删除")
                    }
                }
            }
            if (state.keywords.isEmpty()) {
                Text(
                    "还没有关注词。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("本地备份与迁移", style = MaterialTheme.typography.titleLarge)
            Text(
                "备份包含历史榜单、收藏、感想、标签和笔记，不包含系统密钥或外部凭据。",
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