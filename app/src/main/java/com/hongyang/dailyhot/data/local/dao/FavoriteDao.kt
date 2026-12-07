package com.hongyang.dailyhot.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY favoriteAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE source = :source AND normalizedTitle = :normalizedTitle LIMIT 1")
    suspend fun find(source: String, normalizedTitle: String): FavoriteEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE source = :source AND normalizedTitle = :normalizedTitle)")
    fun observeIsFavorite(source: String, normalizedTitle: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity): Long

    @Update
    suspend fun update(favorite: FavoriteEntity)

    @Delete
    suspend fun delete(favorite: FavoriteEntity)

    @Query("UPDATE favorites SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Long, note: String)

    @Query("UPDATE favorites SET aiSummary = :summary WHERE id = :id")
    suspend fun updateSummary(id: Long, summary: String?)

    @Query("UPDATE favorites SET latestListedDate = :date, latestHeat = :heat, latestRank = :rank WHERE source = :source AND normalizedTitle = :normalizedTitle")
    suspend fun updateLatest(source: String, normalizedTitle: String, date: String, heat: Long, rank: Int)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteById(id: Long)
    @Query("SELECT * FROM favorites")
    suspend fun allNow(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favorites: List<FavoriteEntity>)}