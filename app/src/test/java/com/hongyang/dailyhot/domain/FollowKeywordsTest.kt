package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.domain.util.matchesFollowedTitle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FollowKeywordsTest {
    @Test
    fun matchesCaseInsensitiveKeyword() {
        assertTrue(matchesFollowedTitle("AI 芯片发布新进展", listOf("ai")))
        assertFalse(matchesFollowedTitle("足球比赛结果", listOf("AI")))
    }
}