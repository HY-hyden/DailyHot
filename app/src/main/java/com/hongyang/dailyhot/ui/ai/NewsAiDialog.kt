package com.hongyang.dailyhot.ui.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.ui.components.NativeTextField

@Composable
fun NewsAiDialog(viewModel: NewsAiViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.item ?: return
    val uriHandler = LocalUriHandler.current

    Dialog(
        onDismissRequest = viewModel::dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 760.dp),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (state.mode == NewsAiMode.ASK) "AI 深度提问" else "AI 新闻摘要",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${HotSource.fromStorage(item.source).displayName} · 热度第 ${item.rank} 位",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = viewModel::dismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "关闭")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    if (state.mode == NewsAiMode.ASK) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "核心事实是什么？",
                                "背景和影响是什么？",
                                "有哪些不同观点？"
                            ).forEach { prompt ->
                                AssistChip(
                                    onClick = { viewModel.updateQuestion(prompt) },
                                    label = { Text(prompt) }
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(selected = state.webSearchEnabled) {
                                    viewModel.toggleWebSearch()
                                },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.large
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Language, contentDescription = null)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                ) {
                                    Text("联网搜索全网资料", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "使用 Tavily 搜索，再由 AI 整理并附来源",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.webSearchEnabled,
                                    onCheckedChange = { viewModel.toggleWebSearch() }
                                )
                            }
                        }
                    }
                    if (state.isLoading) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text(
                                if (state.webSearchEnabled) "正在搜索全网并整理答案…" else "正在生成答案…",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    state.answer?.let { answer ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = MaterialTheme.shapes.large
                        ) {
                            SelectionContainer {
                                Text(
                                    text = answer,
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    if (state.sources.isNotEmpty()) {
                        Text("参考来源", style = MaterialTheme.typography.titleMedium)
                        state.sources.forEachIndexed { index, source ->
                            TextButton(
                                onClick = { uriHandler.openUri(source.url) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${index + 1}. ${source.title}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    state.error?.let { error ->
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                }
                if (state.mode == NewsAiMode.ASK) {
                    NativeTextField(
                        value = state.question,
                        onValueChange = viewModel::updateQuestion,
                        label = "向 AI 提问，可要求搜索全网",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Button(
                        onClick = viewModel::ask,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading && state.question.isNotBlank()
                    ) {
                        Text(if (state.webSearchEnabled) "搜索并回答" else "发送")
                    }
                }
            }
        }
    }
}