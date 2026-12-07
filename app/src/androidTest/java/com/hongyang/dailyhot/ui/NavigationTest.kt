package com.hongyang.dailyhot.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hongyang.dailyhot.MainActivity
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigation_reachesMainDestinations() {
        openDestination("历史", "历史热榜")
        openDestination("收藏", "我的收藏")
        openDestination("AI", "AI 新闻问答")
        openDestination("设置", "AI 模型配置")
    }

    private fun openDestination(navLabel: String, screenTitle: String) {
        composeRule.onNodeWithText(navLabel).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(screenTitle).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(screenTitle).assertIsDisplayed()
    }
}