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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
            Text("AI 模型配置", style = MaterialTheme.typography.titleLarge)
            Text(
                "支持 OpenAI-compatible 接口。API Key 只会保存在本机安全存储中。",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = state.baseUrl,
                onValueChange = viewModel::updateBaseUrl,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Base URL") },
                placeholder = { Text("例如 https://api.openai.com/v1/") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.apiKey,
                onValueChange = viewModel::updateApiKey,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("API Key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            OutlinedTextField(
                value = state.model,
                onValueChange = viewModel::updateModel,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("模型名称") },
                placeholder = { Text("例如 gpt-4o-mini 或 deepseek-chat") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.temperature,
                onValueChange = viewModel::updateTemperature,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Temperature（0–2）") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.maxTokens,
                onValueChange = viewModel::updateMaxTokens,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("最大输出 Token") },
                singleLine = true
            )
            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
                Text("保存设置")
            }
            OutlinedButton(
                onClick = viewModel::testConnection,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isTesting
            ) {
                Text(if (state.isTesting) "正在测试…" else "测试连接")
            }
            state.message?.let { message ->
                Text(
                    message,
                    color = if (message.contains("成功")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            Text("本地备份与迁移", style = MaterialTheme.typography.titleLarge)
            Text(
                "备份包含历史榜单、收藏、备注和 AI 会话，不包含 API Key。换手机后重新填写 API Key 即可。",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = state.backupPassword,
                onValueChange = viewModel::updateBackupPassword,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("备份密码（可选）") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Button(
                onClick = {
                    exportLauncher.launch("DailyHot-backup-${LocalDate.now()}.zip")
                },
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
                "模型请求会把你选中的榜单内容发送给对应服务商；应用不会上传收藏和备注到自建服务器。",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}