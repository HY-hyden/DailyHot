package com.hongyang.dailyhot.ui.history

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HistoryDateSummary
import com.hongyang.dailyhot.domain.model.HistorySearchResult
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.matchesFollowedTitle
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.NativeTextField
import com.hongyang.dailyhot.ui.components.SourceFilterRow
import com.hongyang.dailyhot.ui.notes.NewsNoteDialog
import com.hongyang.dailyhot.ui.notes.NotesViewModel
import com.hongyang.dailyhot.ui.reader.AskDoubaoDialog
import com.hongyang.dailyhot.ui.reader.DoubaoLauncher
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    onOpenArticle: (String, String?) -> Unit,
    onOpenDate: (String) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val notesViewModel: NotesViewModel = hiltViewModel()
    val notesState by notesViewModel.state.collectAsStateWithLifecycle()
    val notesByKey = remember(notesState.allNotes) {
        notesState.allNotes.associateBy { it.source to it.normalizedTitle }
    }
    val context = LocalContext.current
    var doubaoItem by remember { mutableStateOf<HotItemEntity?>(null) }
    var thoughtItem by remember { mutableStateOf<HotItemEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HistoryMasthead()
        NativeTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            label = "搜索整个历史新闻库",
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
        if (state.isSearching) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${state.searchResults.size} 条匹配结果",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(modifier = Modifier.weight(1f))
                TextButton(onClick = viewModel::clearSearch) {
                    Text("清除搜索")
                }
            }
            SourceFilterRow(selected = state.selectedSource, onSelected = viewModel::selectSource)
            SearchResults(
                results = state.searchResults,
                modifier = Modifier.weight(1f),
                favoriteKeys = state.favoriteKeys,
                followedKeywords = state.followedKeywords,
                notesByKey = notesByKey,
                onOpenArticle = onOpenArticle,
                onToggleFavorite = viewModel::toggleFavorite,
                onThought = { thoughtItem = it },
                onAskDoubao = { doubaoItem = it }
            )
        } else if (state.dates.isEmpty()) {
            Text(
                text = "还没有历史热榜。每日自动更新后，这里会按日期保存。",
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "${state.dates.size} 个热榜日期",
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(state.dates, key = { it.date }, contentType = { "history-date" }) { summary ->
                    HistoryDateCard(summary = summary, onClick = { onOpenDate(summary.date) })
                }
            }
        }
    }

    thoughtItem?.let { item ->
        val existing = notesByKey[item.source to item.normalizedTitle]
        NewsNoteDialog(
            title = item.title,
            sourceName = HotSource.fromStorage(item.source).displayName,
            initialContent = existing?.content.orEmpty(),
            onDismiss = { thoughtItem = null },
            onSave = { content, _ ->
                notesViewModel.saveThought(item, content)
                thoughtItem = null
            },
            onDelete = existing?.let {
                {
                    notesViewModel.remove(it)
                    thoughtItem = null
                }
            }
        )
    }
    doubaoItem?.let { item ->
        AskDoubaoDialog(
            item = item,
            onDismiss = { doubaoItem = null },
            onSend = { question ->
                doubaoItem = null
                if (!DoubaoLauncher.open(context, item, question)) {
                    Toast.makeText(context, "未打开豆包，问题已复制", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
private fun HistoryMasthead() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp)
    ) {
        Text(
            "THE ARCHIVE",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text("历史热榜", style = MaterialTheme.typography.displaySmall)
        Text(
            "按日期查看，或搜索整个新闻库",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .height(4.dp)
                .fillMaxWidth(0.14f)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun HistoryDateCard(summary: HistoryDateSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    summary.date,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${summary.itemCount} 条新闻 · 更新于 ${formatHistoryTime(summary.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "查看当天热榜",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SearchResults(
    results: List<HistorySearchResult>,
    modifier: Modifier = Modifier,
    favoriteKeys: Set<Pair<String, String>>,
    followedKeywords: List<String>,
    notesByKey: Map<Pair<String, String>, com.hongyang.dailyhot.data.local.entity.NewsNoteEntity>,
    onOpenArticle: (String, String?) -> Unit,
    onToggleFavorite: (HotItemEntity) -> Unit,
    onThought: (HotItemEntity) -> Unit,
    onAskDoubao: (HotItemEntity) -> Unit
) {
    if (results.isEmpty()) {
        Text(
            "没有找到匹配的历史新闻。",
            modifier = Modifier.padding(24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(results, key = { _, result -> "${result.source}|${result.normalizedTitle}" }, contentType = { _, _ -> "search-result" }) { _, result ->
            val item = result.latestItem
            val key = result.source to result.normalizedTitle
            val open = remember(item.id) { { onOpenArticle(item.url, item.title) } }
            val favorite = remember(item.id) { { onToggleFavorite(item) } }
            val thought = remember(item.id) { { onThought(item) } }
            val doubao = remember(item.id) { { onAskDoubao(item) } }
            Text(
                "上榜 ${result.occurrenceCount} 次 · 最近 ${result.latestDate} · 最高第 ${result.bestRank} 名",
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            HotItemCard(
                item = item,
                onOpen = open,
                isFavorite = favoriteKeys.contains(key),
                onFavorite = favorite,
                onThought = thought,
                hasThought = notesByKey.containsKey(key),
                isFollowed = matchesFollowedTitle(item.title, followedKeywords),
                onAskDoubao = doubao,
                displayRank = item.rank,
                showSource = true
            )
        }
    }
}


private fun formatHistoryTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.of("Asia/Shanghai"))
        .format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))