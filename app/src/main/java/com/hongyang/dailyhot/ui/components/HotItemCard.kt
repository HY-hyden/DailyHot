package com.hongyang.dailyhot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HotSource
import java.util.Locale

@Composable
fun HotItemCard(
    item: HotItemEntity,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    onSummarize: (() -> Unit)? = null,
    onAskAi: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${HotSource.fromStorage(item.source).displayName}  #${item.rank}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = formatHeat(item.heat), style = MaterialTheme.typography.labelMedium)
            }
            Text(
                text = item.title,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSummarize?.invoke() }, enabled = onSummarize != null) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = "AI 摘要")
                }
                IconButton(onClick = { onAskAi?.invoke() }, enabled = onAskAi != null) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "向 AI 提问")
                }
                IconButton(onClick = { onFavorite?.invoke() }, enabled = onFavorite != null) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏"
                    )
                }
                IconButton(onClick = onOpen) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = "打开原链接")
                }
            }
        }
    }
}

fun formatHeat(value: Long): String = when {
    value <= 0 -> "—"
    value >= 100_000_000 -> String.format(Locale.CHINA, "%.1f亿", value / 100_000_000.0)
    value >= 10_000 -> String.format(Locale.CHINA, "%.1f万", value / 10_000.0)
    else -> value.toString()
}