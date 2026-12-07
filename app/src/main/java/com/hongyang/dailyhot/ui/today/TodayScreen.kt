package com.hongyang.dailyhot.ui.today

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.matchesFollowedTitle
import com.hongyang.dailyhot.ui.notes.NewsNoteDialog
import com.hongyang.dailyhot.ui.notes.NotesViewModel
import com.hongyang.dailyhot.ui.reader.AskDoubaoDialog
import com.hongyang.dailyhot.ui.reader.DoubaoLauncher
import com.hongyang.dailyhot.ui.components.CrossPlatformHotspotCard
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.components.SourceFilterRow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    onOpenArticle: (String, String?) -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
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
        TodayMasthead(
            date = state.date,
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh
        )
        SourceStatusStrip(state.statuses)
        SourceFilterRow(
            selected = state.selectedSource,
            onSelected = viewModel::selectSource,
            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = state.onlyFollowed,
                onClick = viewModel::toggleOnlyFollowed,
                enabled = state.followedKeywords.isNotEmpty(),
                label = { Text("只看关注 ${state.followedCount}") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(
                selected = state.showCrossPlatform,
                onClick = viewModel::toggleCrossPlatform,
                enabled = state.crossPlatformHotspots.isNotEmpty(),
                label = { Text("跨平台聚合 ${state.crossPlatformHotspots.size}") }
            )
        }
        DividerLine()
        if (state.displayItems.isEmpty() && !state.isRefreshing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("热榜暂时空白", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text("点击右上角刷新，或等待每日自动更新", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.showCrossPlatform) {
                    item {
                        FeedHeading(
                            count = state.crossPlatformHotspots.size,
                            source = null,
                            updatedAt = state.lastUpdatedAt,
                            customTitle = "跨平台热点"
                        )
                    }
                    itemsIndexed(
                        state.crossPlatformHotspots,
                        key = { _, hotspot -> hotspot.title },
                        contentType = { _, _ -> "cross-platform-hotspot" }
                    ) { _, hotspot ->
                        CrossPlatformHotspotCard(
                            hotspot = hotspot,
                            onOpen = {
                                hotspot.items.firstOrNull()?.let { onOpenArticle(it.url, it.title) }
                            }
                        )
                    }
                } else {
                    item {
                        FeedHeading(
                            count = state.displayItems.size,
                            source = state.selectedSource,
                            updatedAt = state.lastUpdatedAt
                        )
                    }
                    itemsIndexed(state.displayItems, key = { _, item -> item.id }, contentType = { _, _ -> "hot-item" }) { index, item ->
                        val openArticle = remember(item.id) { { onOpenArticle(item.url, item.title) } }
                        val toggleFavorite = remember(item.id) { { viewModel.toggleFavorite(item) } }
                        val editThought = remember(item.id) { { thoughtItem = item } }
                        val askDoubao = remember(item.id) { { doubaoItem = item } }
                        HotItemCard(
                            item = item,
                            onOpen = openArticle,
                            isFavorite = state.favoriteKeys.contains(item.source to item.normalizedTitle),
                            onFavorite = toggleFavorite,
                            onThought = editThought,
                            hasThought = notesByKey.containsKey(item.source to item.normalizedTitle),
                            isFollowed = matchesFollowedTitle(item.title, state.followedKeywords),
                            onAskDoubao = askDoubao,
                            displayRank = if (state.selectedSource == null) index + 1 else item.rank,
                            showSource = state.selectedSource == null,
                            normalizedScore = if (state.selectedSource == null) state.normalizedScores[item.id] else null
                        )
                    }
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
private fun TodayMasthead(date: String, isRefreshing: Boolean, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "THE DAILY BRIEF",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "今日热榜",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = date.replace("-", " / "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledIconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = "刷新热榜")
                }
            }
        }
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .width(52.dp)
                .height(4.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun SourceStatusStrip(statuses: List<SourceStatusEntity>) {
    if (statuses.isEmpty()) return
    val sortedStatuses = remember(statuses) {
        statuses.sortedBy { HotSource.entries.indexOf(HotSource.fromStorage(it.source)) }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sortedStatuses.forEach { status ->
            val source = HotSource.fromStorage(status.source)
            val ok = status.status != "FAILED"
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (ok) Color(0xFF2E8B57) else MaterialTheme.colorScheme.error)
                    )
                    Text(
                        text = source.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (ok) {
                        Text(
                            text = status.itemCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedHeading(count: Int, source: HotSource?, updatedAt: Long?, customTitle: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = customTitle ?: source?.displayName ?: "热榜流",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "$count 条 · ${updatedAt?.let(::formatTime) ?: "等待更新"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "LIVE",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    )
}

private fun formatTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.of("Asia/Shanghai"))
        .format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))
