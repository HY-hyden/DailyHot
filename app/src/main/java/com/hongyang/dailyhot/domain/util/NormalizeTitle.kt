package com.hongyang.dailyhot.domain.util

import java.util.Locale

fun normalizeTitle(value: String): String =
    value.filter { it.isLetterOrDigit() }.lowercase(Locale.ROOT)