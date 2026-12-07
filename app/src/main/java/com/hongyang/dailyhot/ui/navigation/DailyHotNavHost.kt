package com.hongyang.dailyhot.ui.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.ui.favorites.FavoritesScreen
import com.hongyang.dailyhot.ui.history.HistoryScreen
import com.hongyang.dailyhot.ui.reader.ArticleReaderScreen
import com.hongyang.dailyhot.ui.reader.DoubaoLauncher
import com.hongyang.dailyhot.ui.reader.ExternalVideoLauncher
import com.hongyang.dailyhot.ui.settings.SettingsScreen
import com.hongyang.dailyhot.ui.today.TodayScreen

private const val READER_ROUTE = "reader"
private const val READER_PATTERN = "$READER_ROUTE/{url}"

@Composable
fun DailyHotNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.TODAY.route
    val context = LocalContext.current
    val openArticle: (String, String?) -> Unit = { url, title ->
        if (!ExternalVideoLauncher.open(context, url, title)) {
            navController.navigate("$READER_ROUTE/${Uri.encode(url)}")
        }
    }
    val askDoubao: (HotItemEntity) -> Unit = { item ->
        if (!DoubaoLauncher.open(context, item)) {
            Toast.makeText(context, "未打开豆包，新闻内容已复制", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute != READER_PATTERN) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        AppDestination.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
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
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.TODAY.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.TODAY.route) { TodayScreen(onOpenArticle = openArticle, onAskDoubao = askDoubao) }
            composable(AppDestination.HISTORY.route) { HistoryScreen(onOpenArticle = openArticle, onAskDoubao = askDoubao) }
            composable(AppDestination.FAVORITES.route) { FavoritesScreen(onOpenArticle = openArticle) }
            composable(AppDestination.SETTINGS.route) { SettingsScreen() }
            composable(
                route = READER_PATTERN,
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { entry ->
                val encodedUrl = entry.arguments?.getString("url").orEmpty()
                ArticleReaderScreen(
                    url = Uri.decode(encodedUrl),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}