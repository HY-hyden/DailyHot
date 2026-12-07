package com.hongyang.dailyhot.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    TODAY("today", "今日", Icons.Outlined.Today),
    HISTORY("history", "历史", Icons.Outlined.History),
    FAVORITES("favorites", "收藏", Icons.Outlined.Star),
    NOTES("notes", "笔记", Icons.Outlined.EditNote),
    SETTINGS("settings", "设置", Icons.Outlined.Settings)
}