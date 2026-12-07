package com.hongyang.dailyhot.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.hongyang.dailyhot.data.local.DailyHotDatabase
import com.hongyang.dailyhot.data.settings.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

sealed interface ImportResult {
    data class Success(val importedFavorites: Int, val importedSnapshots: Int, val importedNotes: Int) : ImportResult
    data class Failure(val message: String, val preservedExistingData: Boolean = true) : ImportResult
}

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: DailyHotDatabase,
    private val settingsRepository: SettingsRepository
) {
    suspend fun export(uri: Uri, password: String?): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupPayload(
                snapshots = database.hotlistDao().allSnapshots(),
                hotItems = database.hotlistDao().allItems(),
                sourceStatuses = database.hotlistDao().allStatuses(),
                favorites = database.favoriteDao().allNow(),
                notes = database.newsNoteDao().allNow(),
                conversations = database.aiDao().allConversationsNow(),
                messages = database.aiDao().allMessagesNow(),
                settings = settingsRepository.settings.first()
            )
            context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                BackupArchive.write(output, payload, password)
            } ?: error("无法打开备份文件")
        }
    }

    suspend fun import(uri: Uri, password: String?): ImportResult = withContext(Dispatchers.IO) {
        runCatching {
            val payload = context.contentResolver.openInputStream(uri)?.use { input ->
                BackupArchive.read(input, password)
            } ?: error("无法读取备份文件")

            database.withTransaction {
                database.hotlistDao().insertSnapshots(payload.snapshots)
                database.hotlistDao().insertStatuses(payload.sourceStatuses)
                database.hotlistDao().upsertItems(payload.hotItems)
                database.favoriteDao().insertAll(payload.favorites)
                database.newsNoteDao().insertAll(payload.notes)
                database.aiDao().insertConversations(payload.conversations)
                database.aiDao().insertMessages(payload.messages)
            }
            settingsRepository.save(payload.settings)
            ImportResult.Success(payload.favorites.size, payload.snapshots.size, payload.notes.size)
        }.getOrElse {
            ImportResult.Failure(it.message ?: "导入失败")
        }
    }
}