package com.hongyang.dailyhot.ui.today

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.ui.ai.NewsAiDialog
import com.hongyang.dailyhot.ui.ai.NewsAiViewModel
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.SourceFilterRow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(viewModel: TodayViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val aiViewModel: NewsAiViewModel = hiltViewModel()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("今日热榜", fontWeight = FontWeight.Bold)
                    Text(state.date, style = MaterialTheme.typography.labelMedium)
                }
            },
            actions = {
                IconButton(onClick = viewModel::refresh, enabled = !state.isRefreshing) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = "刷新热榜")
                    }
                }
            }
        )
        state.lastUpdatedAt?.let { timestamp ->
            Text(
                text = "最后更新：${formatTime(timestamp)}",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (state.error != null) {
            Text(
                text = state.error.orEmpty(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        SourceStatusStrip(state.statuses)
        SourceFilterRow(
            selected = state.selectedSource,
            onSelected = viewModel::selectSource,
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
        )
        HorizontalDivider()
        if (state.filteredItems.isEmpty() && !state.isRefreshing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("暂无热榜数据", style = MaterialTheme.typography.titleMedium)
                Text("点击右上角刷新，或等待每日自动更新")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filteredItems, key = { it.id }) { item ->
                    HotItemCard(
                        item = item,
                        onOpen = { uriHandler.openUri(item.url) },
                        isFavorite = state.favoriteKeys.contains(item.source to item.normalizedTitle),
                        onFavorite = { viewModel.toggleFavorite(item) },
                        onSummarize = { aiViewModel.summarize(item) },
                        onAskAi = { aiViewModel.openAsk(item) }
                    )
                }
            }
        }
    }
    NewsAiDialog(aiViewModel)
}

@Composable
private fun SourceStatusStrip(statuses: List<SourceStatusEntity>) {
    if (statuses.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        statuses.forEach { status ->
            val ok = status.status != "FAILED"
            AssistChip(
                onClick = { },
                label = {
                    Text(
                        if (ok) "${HotSource.fromStorage(status.source).displayName} ${status.itemCount}条"
                        else "${HotSource.fromStorage(status.source).displayName} 失败"
                    )
                }
            )
        }
    }
}

private fun formatTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.of("Asia/Shanghai"))
        .format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))