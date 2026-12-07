package com.hongyang.dailyhot.domain.usecase

import com.hongyang.dailyhot.data.remote.BaiduSourceAdapter
import com.hongyang.dailyhot.data.remote.BilibiliSourceAdapter
import com.hongyang.dailyhot.data.remote.DouyinSourceAdapter
import com.hongyang.dailyhot.data.remote.HotSourceAdapter
import com.hongyang.dailyhot.data.remote.ThePaperSourceAdapter
import com.hongyang.dailyhot.data.remote.ToutiaoSourceAdapter
import com.hongyang.dailyhot.data.remote.WeiboSourceAdapter
import com.hongyang.dailyhot.domain.model.FetchResult
import com.hongyang.dailyhot.domain.model.SourceStatus
import com.hongyang.dailyhot.domain.model.SourceStatusType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject

class FetchTodayHotlistUseCase @Inject constructor(
    weibo: WeiboSourceAdapter,
    baidu: BaiduSourceAdapter,
    douyin: DouyinSourceAdapter,
    toutiao: ToutiaoSourceAdapter,
    bilibili: BilibiliSourceAdapter,
    thePaper: ThePaperSourceAdapter
) {
    private val adapters: List<HotSourceAdapter> = listOf(weibo, baidu, douyin, toutiao, bilibili, thePaper)

    suspend operator fun invoke(): FetchResult = supervisorScope {
        val results = adapters.map { adapter ->
            async {
                runCatching { adapter.fetch() }
                    .fold(
                        onSuccess = { items ->
                            if (items.isEmpty()) {
                                adapter.source to Result.failure<List<com.hongyang.dailyhot.domain.model.HotItem>>(IllegalStateException("未获取到数据"))
                            } else {
                                adapter.source to Result.success(items)
                            }
                        },
                        onFailure = { error -> adapter.source to Result.failure(error) }
                    )
            }
        }.awaitAll()

        FetchResult(
            items = results.flatMap { (_, result) -> result.getOrNull().orEmpty() },
            statuses = results.map { (source, result) ->
                if (result.isSuccess) {
                    SourceStatus(
                        source = source,
                        status = SourceStatusType.SUCCESS,
                        itemCount = result.getOrThrow().size
                    )
                } else {
                    SourceStatus(
                        source = source,
                        status = SourceStatusType.FAILED,
                        message = result.exceptionOrNull()?.message ?: "抓取失败",
                        itemCount = 0
                    )
                }
            }
        )
    }
}