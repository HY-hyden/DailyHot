package com.hongyang.dailyhot.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hongyang.dailyhot.domain.model.HotSource

@Composable
fun SourceFilterRow(
    selected: HotSource?,
    onSelected: (HotSource?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelected(null) },
            label = { Text("全部") }
        )
        HotSource.entries.forEach { source ->
            FilterChip(
                selected = selected == source,
                onClick = { onSelected(source) },
                label = { Text(source.displayName) }
            )
        }
    }
}