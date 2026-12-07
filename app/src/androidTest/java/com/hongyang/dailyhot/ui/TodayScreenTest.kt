package com.hongyang.dailyhot.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.ui.components.HotItemCard
import com.hongyang.dailyhot.ui.theme.DailyHotTheme
import org.junit.Rule
import org.junit.Test

class TodayScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hotItemCard_displaysTitleAndHeat() {
        composeRule.setContent {
            DailyHotTheme {
                HotItemCard(
                    item = HotItemEntity(
                        id = 1,
                        date = "2026-12-07",
                        source = "WEIBO",
                        rank = 1,
                        title = "测试热榜新闻",
                        normalizedTitle = "测试热榜新闻",
                        heat = 123000,
                        url = "https://example.com",
                        fetchedAt = 1,
                        isEntertainment = false,
                        relevanceTags = ""
                    ),
                    onOpen = {}
                )
            }
        }

        composeRule.onNodeWithText("测试热榜新闻").assertIsDisplayed()
        composeRule.onNodeWithText("12.3万").assertIsDisplayed()
    }
}