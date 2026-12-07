package com.hongyang.dailyhot.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.data.local.entity.AiMessageEntity
import com.hongyang.dailyhot.domain.model.AiContextType
import com.hongyang.dailyhot.ui.components.NativeTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(viewModel: AiViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("AI 新闻问答", fontWeight = FontWeight.Bold) },
            actions = {
                TextButton(onClick = viewModel::newConversation) {
                    Text("新会话")
                }
                IconButton(onClick = viewModel::clearCurrentConversation) {
                    Icon(Icons.Outlined.Delete, contentDescription = "删除当前会话")
                }
            }
        )
        Text(
            "选择 AI 使用的榜单范围",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.labelMedium
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AiContextType.entries) { type ->
                FilterChip(
                    selected = state.contextType == type,
                    onClick = { viewModel.selectContext(type) },
                    label = {
                        Text(
                            when (type) {
                                AiContextType.TODAY -> "今日榜单"
                                AiContextType.HISTORY_DATE -> "历史日期"
                                AiContextType.FAVORITES -> "我的收藏"
                            }
                        )
                    }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("联网搜索", style = MaterialTheme.typography.labelLarge)
                Text(
                    "使用 Tavily 搜索全网并附参考来源",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = state.webSearchEnabled,
                onCheckedChange = { viewModel.toggleWebSearch() }
            )
        }
        if (state.contextType == AiContextType.HISTORY_DATE) {
            OutlinedTextField(
                value = state.contextDate,
                onValueChange = viewModel::updateContextDate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                label = { Text("日期 YYYY-MM-DD") },
                singleLine = true
            )
        }
        if (state.conversations.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.conversations, key = { it.id }) { conversation ->
                    AssistChip(
                        onClick = { viewModel.loadConversation(conversation.id) },
                        label = { Text(conversation.title) }
                    )
                }
            }
        }
        state.error?.let {
            Text(
                it,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.error
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.messages.isEmpty()) {
                item {
                    Text(
                        "问 AI：今天的重点是什么？有哪些与 AI 或考公相关？",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(state.messages, key = { it.id }) { message ->
                MessageCard(message)
            }
            if (state.isSending) {
                item {
                    Text(
                        if (state.webSearchEnabled) "正在搜索全网并整理答案…" else "AI 正在思考…",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            if (state.sources.isNotEmpty()) {
                item { Text("参考来源", style = MaterialTheme.typography.titleMedium) }
                items(state.sources, key = { it.url }) { source ->
                    TextButton(
                        onClick = { uriHandler.openUri(source.url) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(source.title, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NativeTextField(
                value = state.question,
                onValueChange = viewModel::updateQuestion,
                label = "基于当前榜单提问",
                modifier = Modifier.weight(1f),
                singleLine = false,
                minLines = 2
            )
            IconButton(onClick = viewModel::send, enabled = !state.isSending) {
                Icon(Icons.Outlined.Send, contentDescription = "发送")
            }
        }
    }
}

@Composable
private fun MessageCard(message: AiMessageEntity) {
    val isUser = message.role == "user"
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                if (isUser) "你" else "AI",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(message.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}