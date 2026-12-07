package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import javax.inject.Inject

class SaveSnapshotUseCase @Inject constructor(
    private val repository: HotlistRepository
) {
    suspend operator fun invoke(result: FetchResult) = repository.save(result)
}