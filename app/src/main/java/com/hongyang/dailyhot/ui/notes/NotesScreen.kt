package com.hongyang.dailyhot.ui.notes

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.util.buildNotesMarkdown
import com.hongyang.dailyhot.domain.util.parseNoteTags
import com.hongyang.dailyhot.ui.components.NativeTextField
import com.hongyang.dailyhot.ui.components.SourceFilterRow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun NotesScreen(
    onOpenArticle: (String, String?) -> Unit,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<NewsNoteEntity?>(null) }
    var pendingMarkdown by remember { mutableStateOf("") }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val success = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                            output.writer(Charsets.UTF_8).use { it.write(pendingMarkdown) }
                        } ?: error("无法打开文件")
                    }.isSuccess
                }
                Toast.makeText(
                    context,
                    if (success) "Markdown 已导出" else "导出失败",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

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
                "MY NOTES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("我的笔记", style = MaterialTheme.typography.displaySmall)
            Text(
                "${state.allNotes.size} 条新闻感想",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { state.allNotes.randomOrNull()?.let { editing = it } },
                    enabled = state.allNotes.isNotEmpty()
                ) {
                    Text("随机回顾")
                }
                TextButton(
                    onClick = {
                        pendingMarkdown = buildNotesMarkdown(state.allNotes)
                        exportLauncher.launch("DailyHot-notes-${LocalDate.now()}.md")
                    },
                    enabled = state.allNotes.isNotEmpty()
                ) {
                    Text("导出 Markdown")
                }
            }
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .height(4.dp)
                    .fillMaxWidth(0.14f)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        NativeTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            label = "搜索新闻标题或感想",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        SourceFilterRow(
            selected = state.selectedSource,
            onSelected = viewModel::selectSource
        )
        if (state.availableTags.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedTag == null,
                    onClick = { viewModel.selectTag(null) },
                    label = { Text("全部标签") }
                )
                state.availableTags.forEach { tag ->
                    FilterChip(
                        selected = state.selectedTag == tag,
                        onClick = { viewModel.selectTag(if (state.selectedTag == tag) null else tag) },
                        label = { Text(tag) }
                    )
                }
            }
        }

        if (state.notes.isEmpty()) {
            Text(
                text = if (state.allNotes.isEmpty()) {
                    "还没有感想。回到热榜，点击新闻卡片里的“感想”开始记录。"
                } else {
                    "没有匹配的笔记。"
                },
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notes, key = { it.id }, contentType = { "note" }) { note ->
                    NoteCard(
                        note = note,
                        onEdit = { editing = note },
                        onOpenArticle = { onOpenArticle(note.url, note.title) }
                    )
                }
            }
        }
    }

    editing?.let { note ->
        NewsNoteDialog(
            title = note.title,
            sourceName = HotSource.fromStorage(note.source).displayName,
            initialContent = note.content,
            initialTags = com.hongyang.dailyhot.domain.util.parseNoteTags(note.tags).joinToString("，"),
            showTags = true,
            onDismiss = { editing = null },
            onSave = { content, tags ->
                viewModel.updateNote(note, content, tags)
                editing = null
            },
            onDelete = {
                viewModel.remove(note)
                editing = null
            }
        )
    }
}

@Composable
private fun NoteCard(
    note: NewsNoteEntity,
    onEdit: () -> Unit,
    onOpenArticle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    HotSource.fromStorage(note.source).displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    " · ${formatNoteTime(note.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(modifier = Modifier.weight(1f))
                Icon(
                    Icons.Outlined.EditNote,
                    contentDescription = "编辑感想",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            val tags = parseNoteTags(note.tags)
            if (tags.isNotEmpty()) {
                Text(
                    tags.joinToString("  ") { "#$it" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TextButton(
                onClick = onOpenArticle,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null)
                Text("查看新闻", modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

private fun formatNoteTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.of("Asia/Shanghai"))
        .format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))