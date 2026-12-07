package com.hongyang.dailyhot.data.repository

import com.hongyang.dailyhot.data.local.dao.NewsNoteDao
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.repository.NewsNoteRepository
import com.hongyang.dailyhot.domain.util.normalizeTitle
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class NewsNoteRepositoryImpl @Inject constructor(
    private val dao: NewsNoteDao
) : NewsNoteRepository {
    override fun observeAll(): Flow<List<NewsNoteEntity>> = dao.observeAll()

    override suspend fun save(item: HotItemEntity, content: String) {
        val normalized = normalizeTitle(item.title)
        val existing = dao.find(item.source, normalized)
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            if (existing != null) dao.delete(existing)
            return
        }
        val now = System.currentTimeMillis()
        dao.upsert(
            NewsNoteEntity(
                id = existing?.id ?: 0,
                source = item.source,
                normalizedTitle = normalized,
                title = item.title,
                url = item.url,
                content = trimmed,
                tags = existing?.tags.orEmpty(),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                lastListedDate = item.date,
                lastHeat = item.heat,
                lastRank = item.rank
            )
        )
    }

    override suspend fun update(note: NewsNoteEntity, content: String, tags: List<String>) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            dao.delete(note)
        } else {
            dao.upsert(
                note.copy(
                    content = trimmed,
                    tags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString("|"),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun remove(note: NewsNoteEntity) = dao.delete(note)
}