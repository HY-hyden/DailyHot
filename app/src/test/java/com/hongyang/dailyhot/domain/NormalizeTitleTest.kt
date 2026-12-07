package com.hongyang.dailyhot.domain

import com.hongyang.dailyhot.domain.util.normalizeTitle
import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizeTitleTest {
    @Test
    fun removesWhitespaceAndPunctuationCaseInsensitively() {
        assertEquals(
            "国务院安委会挂牌督办26死隧道事故",
            normalizeTitle("国务院安委会挂牌督办 26死隧道事故")
        )
    }

    @Test
    fun doesNotMergeDifferentTitles() {
        assertEquals("新能源车销量增长", normalizeTitle("新能源车销量增长"))
    }

    @Test
    fun normalizesAsciiCase() {
        assertEquals("ainewmodel", normalizeTitle("AI New-Model"))
    }
}