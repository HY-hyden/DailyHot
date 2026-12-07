package com.hongyang.dailyhot.ui.history

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.matchesFollowedTitle
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.SourceFilterRow
import com.hongyang.dailyhot.ui.notes.NewsNoteDialog
import com.hongyang.dailyhot.ui.notes.NotesViewModel
import com.hongyang.dailyhot.ui.reader.AskDoubaoDialog
import com.hongyang.dailyhot.ui.reader.DoubaoLauncher

@Composable
fun HistoryDetailScreen(
    onBack: () -> Unit,
    onOpenArticle: (String, String?) -> Unit,
    viewModel: HistoryDetailViewModel = hiltViewModel()
) {
    val items by viewModel.filteredItems.collectAsStateWithLifecycle()
    val favoriteKeys by viewModel.favoriteKeys.collectAsStateWithLifecycle()
    val followedKeywords by viewModel.followedKeywords.collectAsStateWithLifecycle()
    val onlyFollowed by viewModel.onlyFollowedState.collectAsStateWithLifecycle()
    val notesViewModel: NotesViewModel = hiltViewModel()
    val notesState by notesViewModel.state.collectAsStateWithLifecycle()
    val notesByKey = remember(notesState.allNotes) {
        notesState.allNotes.associateBy { it.source to it.normalizedTitle }
    }
    val context = LocalContext.current
    var selectedSource by remember { mutableStateOf<HotSource?>(null) }
    var doubaoItem by remember { mutableStateOf<HotItemEntity?>(null) }
    var thoughtItem by remember { mutableStateOf<HotItemEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回日期列表")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "历史热榜",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    viewModel.date,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "${items.size} 条",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SourceFilterRow(
            selected = selectedSource,
            onSelected = {
                selectedSource = it
                viewModel.selectSource(it)
            }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = onlyFollowed,
                onClick = viewModel::toggleOnlyFollowed,
                enabled = followedKeywords.isNotEmpty(),
                label = { Text("只看关注") }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        )
        if (items.isEmpty()) {
            Text(
                "当天没有热榜记录。",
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
                itemsIndexed(items, key = { _, item -> item.id }, contentType = { _, _ -> "history-detail-item" }) { index, item ->
                    val key = item.source to item.normalizedTitle
                    val open = remember(item.id) { { onOpenArticle(item.url, item.title) } }
                    val favorite = remember(item.id) { { viewModel.toggleFavorite(item) } }
                    val thought = remember(item.id) { { thoughtItem = item } }
                    val doubao = remember(item.id) { { doubaoItem = item } }
                    HotItemCard(
                        item = item,
                        onOpen = open,
                        isFavorite = favoriteKeys.contains(key),
                        onFavorite = favorite,
                        onThought = thought,
                        hasThought = notesByKey.containsKey(key),
                        isFollowed = matchesFollowedTitle(item.title, followedKeywords),
                        onAskDoubao = doubao,
                        displayRank = if (selectedSource == null) index + 1 else item.rank,
                        showSource = selectedSource == null
                    )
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