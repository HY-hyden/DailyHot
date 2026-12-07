package com.hongyang.dailyhot

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun packageName_isStable() {
        assertEquals("com.hongyang.dailyhot", BuildConfig.APPLICATION_ID)
    }
}