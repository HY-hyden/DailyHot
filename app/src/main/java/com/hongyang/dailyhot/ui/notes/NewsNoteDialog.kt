package com.hongyang.dailyhot.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hongyang.dailyhot.ui.components.NativeTextField

@Composable
fun NewsNoteDialog(
    title: String,
    sourceName: String,
    initialContent: String,
    initialTags: String = "",
    showTags: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var content by remember(title, initialContent) { mutableStateOf(initialContent) }
    var tagsText by remember(title, initialTags) { mutableStateOf(initialTags) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .imePadding(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "写感想",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$sourceName · $title",
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                NativeTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = "我的感想",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 5
                )
                if (showTags) {
                    NativeTextField(
                        value = tagsText,
                        onValueChange = { tagsText = it },
                        label = "标签（用逗号分隔）",
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onDelete != null) {
                        TextButton(
                            onClick = {
                                onDelete()
                                onDismiss()
                            }
                        ) {
                            Text("删除")
                        }
                    } else {
                        Text("保存后会出现在“笔记”页", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onDismiss) { Text("取消") }
                        Button(onClick = { onSave(content.trim(), parseTagInput(tagsText)) }) { Text("保存") }
                    }
                }
            }
        }
    }
}

private fun parseTagInput(value: String): List<String> =
    value.split(Regex("[，,|\\s]+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
