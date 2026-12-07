package com.hongyang.dailyhot.ui.history

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.hongyang.dailyhot.ui.notes.NewsNoteDialog
import com.hongyang.dailyhot.ui.notes.NotesViewModel
import com.hongyang.dailyhot.ui.reader.AskDoubaoDialog
import com.hongyang.dailyhot.ui.reader.DoubaoLauncher
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.SourceFilterRow

@Composable
fun HistoryScreen(
    onOpenArticle: (String, String?) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val dates by viewModel.dates.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val items by viewModel.filteredItems.collectAsStateWithLifecycle()
    val favoriteKeys by viewModel.favoriteKeys.collectAsStateWithLifecycle()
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
                selectedDate ?: "选择日期",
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

        if (dates.isEmpty()) {
            Text(
                text = "还没有历史快照。每日自动更新后，这里会按日期保存热榜。",
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dates) { date ->
                    val selected = selectedDate == date
                    Surface(
                        modifier = Modifier.clickable { viewModel.selectDate(date) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = date,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            SourceFilterRow(
                selected = selectedSource,
                onSelected = {
                    selectedSource = it
                    viewModel.selectSource(it)
                }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                selectedSource?.displayName ?: "当日热榜",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${items.size} 条记录",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "ARCHIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                itemsIndexed(items, key = { _, item -> item.id }, contentType = { _, _ -> "hot-item" }) { index, item ->
                    val openArticle = remember(item.id) { { onOpenArticle(item.url, item.title) } }
                    val toggleFavorite = remember(item.id) { { viewModel.toggleFavorite(item) } }
                    val editThought = remember(item.id) { { thoughtItem = item } }
                    val askDoubao = remember(item.id) { { doubaoItem = item } }
                    HotItemCard(
                        item = item,
                        onOpen = openArticle,
                        isFavorite = favoriteKeys.contains(item.source to item.normalizedTitle),
                        onFavorite = toggleFavorite,
                        onThought = editThought,
                        hasThought = notesByKey.containsKey(item.source to item.normalizedTitle),
                        onAskDoubao = askDoubao,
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
            onSave = { content ->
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
