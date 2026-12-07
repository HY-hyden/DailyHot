package com.hongyang.dailyhot.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.ui.components.NativeTextField

@Composable
fun NewsAiDialog(viewModel: NewsAiViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.item ?: return

    Dialog(onDismissRequest = viewModel::dismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(item.title, style = MaterialTheme.typography.titleLarge)
                if (state.mode == NewsAiMode.ASK) {
                    NativeTextField(
                        value = state.question,
                        onValueChange = viewModel::updateQuestion,
                        label = "向 AI 提问",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 2
                    )
                    Button(
                        onClick = viewModel::ask,
                        enabled = !state.isLoading && state.question.isNotBlank()
                    ) {
                        Text("发送")
                    }
                } else {
                    Text("AI 摘要", style = MaterialTheme.typography.titleMedium)
                }
                if (state.isLoading) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator()
                        Text("正在生成…")
                    }
                }
                state.answer?.let { answer ->
                    Text(answer, style = MaterialTheme.typography.bodyMedium)
                }
                state.error?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = viewModel::dismiss) {
                    Text("关闭")
                }
            }
        }
    }
}