package com.hongyang.dailyhot.data.repository

import com.hongyang.dailyhot.data.local.dao.FavoriteDao
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.util.normalizeTitle
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao
) : FavoriteRepository {
    override fun observeFavorites(): Flow<List<FavoriteEntity>> = dao.observeAll()

    override fun observeIsFavorite(item: HotItemEntity): Flow<Boolean> =
        dao.observeIsFavorite(item.source, normalizeTitle(item.title))

    override suspend fun toggle(item: HotItemEntity, note: String): Boolean {
        val normalized = normalizeTitle(item.title)
        val existing = dao.find(item.source, normalized)
        return if (existing != null) {
            dao.delete(existing)
            false
        } else {
            dao.insert(
                FavoriteEntity(
                    source = item.source,
                    normalizedTitle = normalized,
                    title = item.title,
                    url = item.url,
                    note = note,
                    favoriteAt = System.currentTimeMillis(),
                    firstListedDate = item.date,
                    latestListedDate = item.date,
                    latestHeat = item.heat,
                    latestRank = item.rank,
                    aiSummary = null
                )
            )
            true
        }
    }

    override suspend fun setNote(id: Long, note: String) = dao.updateNote(id, note)

    override suspend fun setSummary(id: Long, summary: String?) = dao.updateSummary(id, summary)

    override suspend fun remove(id: Long) = dao.deleteById(id)
}