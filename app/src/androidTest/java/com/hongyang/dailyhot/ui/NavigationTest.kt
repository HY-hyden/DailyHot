package com.hongyang.dailyhot.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
        composeRule.onNodeWithText("历史").performClick()
        composeRule.onNodeWithText("历史热榜").assertIsDisplayed()

        composeRule.onNodeWithText("收藏").performClick()
        composeRule.onNodeWithText("我的收藏").assertIsDisplayed()

        composeRule.onNodeWithText("AI").performClick()
        composeRule.onNodeWithText("AI 新闻问答").assertIsDisplayed()

        composeRule.onNodeWithText("设置").performClick()
        composeRule.onNodeWithText("AI 模型配置").assertIsDisplayed()
    }
}