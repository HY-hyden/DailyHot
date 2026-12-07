package com.hongyang.dailyhot.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hongyang.dailyhot.data.local.entity.DailySnapshotEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var database: DailyHotDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, DailyHotDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun snapshotAndItem_roundTrip() = runBlocking {
        database.hotlistDao().upsertSnapshot(DailySnapshotEntity("2026-12-07", 1, 2, 5, 0))
        database.hotlistDao().upsertItems(listOf(HotItemEntity(1, "2026-12-07", "WEIBO", 1, "测试新闻", "测试新闻", 10, "https://example.com", 2, false, "")))
        assertEquals("测试新闻", database.hotlistDao().itemsForDate("2026-12-07").single().title)
    }
}