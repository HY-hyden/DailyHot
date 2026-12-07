package com.hongyang.dailyhot.data.repository

import com.hongyang.dailyhot.data.local.dao.NewsNoteDao
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NewsNoteRepositoryTest {
    @Test
    fun saveTrimsThoughtAndKeepsOneNotePerNews() = runTest {
        val dao = FakeNewsNoteDao()
        val repository = NewsNoteRepositoryImpl(dao)
        val item = hotItem()

        repository.save(item, "  第一条感想  ")
        repository.save(item.copy(title = item.title), "  修改后的感想  ")

        val saved = dao.find(item.source, "测试新闻")
        assertEquals("修改后的感想", saved?.content)
        assertEquals(1, dao.notes.value.size)
    }

    @Test
    fun savingBlankContentDeletesExistingThought() = runTest {
        val dao = FakeNewsNoteDao()
        val repository = NewsNoteRepositoryImpl(dao)
        val item = hotItem()

        repository.save(item, "准备删除的感想")
        repository.save(item, "   ")

        assertNull(dao.find(item.source, "测试新闻"))
    }

    private fun hotItem() = HotItemEntity(
        id = 1,
        date = "2026-12-07",
        source = "WEIBO",
        rank = 1,
        title = "测试新闻",
        normalizedTitle = "测试新闻",
        heat = 100,
        url = "https://example.com/news",
        fetchedAt = 1,
        isEntertainment = false,
        relevanceTags = ""
    )
}

private class FakeNewsNoteDao : NewsNoteDao {
    val notes = MutableStateFlow<List<NewsNoteEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<NewsNoteEntity>> = notes

    override suspend fun find(source: String, normalizedTitle: String): NewsNoteEntity? =
        notes.value.firstOrNull { it.source == source && it.normalizedTitle == normalizedTitle }

    override suspend fun upsert(note: NewsNoteEntity): Long {
        val id = if (note.id == 0L) nextId++ else note.id
        val stored = note.copy(id = id)
        notes.value = notes.value.filterNot {
            it.source == note.source && it.normalizedTitle == note.normalizedTitle
        } + stored
        return id
    }

    override suspend fun delete(note: NewsNoteEntity) {
        notes.value = notes.value.filterNot { it.id == note.id }
    }

    override suspend fun allNow(): List<NewsNoteEntity> = notes.value

    override suspend fun insertAll(notes: List<NewsNoteEntity>) {
        this.notes.value = notes
    }
}