package com.hongyang.dailyhot.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hongyang.dailyhot.domain.usecase.FetchTodayHotlistUseCase
import com.hongyang.dailyhot.domain.usecase.SaveSnapshotUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailySnapshotWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val fetchTodayHotlist: FetchTodayHotlistUseCase,
    private val saveSnapshot: SaveSnapshotUseCase
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = runCatching {
        saveSnapshot(fetchTodayHotlist())
    }.fold(
        onSuccess = { Result.success() },
        onFailure = { Result.retry() }
    )
}