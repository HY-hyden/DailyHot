package com.hongyang.dailyhot.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.ui.components.NativeTextField

@Composable
fun FavoriteDetailDialog(
    favorite: FavoriteEntity,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onRemove: () -> Unit,
    onOpenLink: () -> Unit
) {
    var note by remember(favorite.id) { mutableStateOf(favorite.note) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(favorite.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${HotSource.fromStorage(favorite.source).displayName} · " +
                        "首次上榜 ${favorite.firstListedDate} · 最近 ${favorite.latestListedDate}",
                    style = MaterialTheme.typography.labelMedium
                )
                NativeTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "个人备注",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 3
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onOpenLink) { Text("打开原链接") }
                    TextButton(onClick = { onRemove(); onDismiss() }) { Text("取消收藏") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("关闭") }
                    TextButton(onClick = { onSaveNote(note); onDismiss() }) { Text("保存备注") }
                }
            }
        }
    }
}