package com.hongyang.dailyhot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_snapshots")
data class DailySnapshotEntity(
    @PrimaryKey val date: String,
    val createdAt: Long,
    val updatedAt: Long,
    val sourceSuccessCount: Int,
    val sourceFailureCount: Int
)