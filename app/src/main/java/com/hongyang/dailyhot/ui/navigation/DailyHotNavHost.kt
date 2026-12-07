package com.hongyang.dailyhot.ui.navigation

import android.net.Uri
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
import com.hongyang.dailyhot.ui.favorites.FavoritesScreen
import com.hongyang.dailyhot.ui.history.HistoryDetailScreen
import com.hongyang.dailyhot.ui.history.HistoryScreen
import com.hongyang.dailyhot.ui.notes.NotesScreen
import com.hongyang.dailyhot.ui.reader.ArticleReaderScreen
import com.hongyang.dailyhot.ui.reader.ExternalVideoLauncher
import com.hongyang.dailyhot.ui.settings.SettingsScreen
import com.hongyang.dailyhot.ui.today.TodayScreen

private const val READER_ROUTE = "reader"
private const val READER_PATTERN = "$READER_ROUTE/{url}"
private const val HISTORY_DETAIL_ROUTE = "history-date"
private const val HISTORY_DETAIL_PATTERN = "$HISTORY_DETAIL_ROUTE/{date}"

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
                            val selected = currentRoute == destination.route ||
                                (destination == AppDestination.HISTORY && currentRoute == HISTORY_DETAIL_PATTERN)
                            NavigationBarItem(
                                selected = selected,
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
            composable(AppDestination.TODAY.route) { TodayScreen(onOpenArticle = openArticle) }
            composable(AppDestination.HISTORY.route) {
                HistoryScreen(
                    onOpenArticle = openArticle,
                    onOpenDate = { date ->
                        navController.navigate("$HISTORY_DETAIL_ROUTE/${Uri.encode(date)}")
                    }
                )
            }
            composable(
                route = HISTORY_DETAIL_PATTERN,
                arguments = listOf(navArgument("date") { type = NavType.StringType })
            ) {
                HistoryDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenArticle = openArticle
                )
            }
            composable(AppDestination.FAVORITES.route) { FavoritesScreen(onOpenArticle = openArticle) }
            composable(AppDestination.NOTES.route) { NotesScreen(onOpenArticle = openArticle) }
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
