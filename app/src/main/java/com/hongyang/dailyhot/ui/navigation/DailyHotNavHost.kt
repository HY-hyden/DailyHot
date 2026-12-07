package com.hongyang.dailyhot.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hongyang.dailyhot.ui.common.FeaturePlaceholderScreen
import com.hongyang.dailyhot.ui.favorites.FavoritesScreen
import com.hongyang.dailyhot.ui.history.HistoryScreen
import com.hongyang.dailyhot.ui.today.TodayScreen

@Composable
fun DailyHotNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.TODAY.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.TODAY.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.TODAY.route) { TodayScreen() }
            composable(AppDestination.HISTORY.route) { HistoryScreen() }
            composable(AppDestination.FAVORITES.route) { FavoritesScreen() }
            composable(AppDestination.AI.route) {
                FeaturePlaceholderScreen("AI 问答", "配置模型后可对榜单内容提问")
            }
            composable(AppDestination.SETTINGS.route) {
                FeaturePlaceholderScreen("设置", "AI 模型和备份功能将在后续接入")
            }
        }
    }
}