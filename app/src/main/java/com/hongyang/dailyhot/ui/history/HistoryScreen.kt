package com.hongyang.dailyhot.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.ui.ai.NewsAiDialog
import com.hongyang.dailyhot.ui.ai.NewsAiViewModel
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.SourceFilterRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val dates by viewModel.dates.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val items by viewModel.filteredItems.collectAsStateWithLifecycle()
    val favoriteKeys by viewModel.favoriteKeys.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val aiViewModel: NewsAiViewModel = hiltViewModel()
    var selectedSource by remember { mutableStateOf<HotSource?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("历史热榜", fontWeight = FontWeight.Bold)
                    Text(selectedDate ?: "选择日期", style = MaterialTheme.typography.labelMedium)
                }
            }
        )
        if (dates.isEmpty()) {
            Text(
                text = "还没有历史快照。每日自动更新后，这里会按日期保存热榜。",
                modifier = Modifier.padding(24.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dates) { date ->
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { viewModel.selectDate(date) },
                        label = { Text(date) }
                    )
                }
            }
            SourceFilterRow(
                selected = selectedSource,
                onSelected = {
                    selectedSource = it
                    viewModel.selectSource(it)
                }
            )
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    HotItemCard(
                        item = item,
                        onOpen = { uriHandler.openUri(item.url) },
                        isFavorite = favoriteKeys.contains(item.source to item.normalizedTitle),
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