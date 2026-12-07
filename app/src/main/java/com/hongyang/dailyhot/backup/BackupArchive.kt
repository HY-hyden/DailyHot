package com.hongyang.dailyhot.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@Serializable
data class BackupManifest(
    val schemaVersion: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val encrypted: Boolean
)

object BackupArchive {
    private val json = Json { ignoreUnknownKeys = true }
    private const val manifestName = "manifest.json"
    private const val payloadName = "payload.json"
    private const val encryptedPayloadName = "payload.enc"

    fun write(output: OutputStream, payload: BackupPayload, password: String?) {
        val encrypted = !password.isNullOrBlank()
        val content = BackupSerializer.encode(payload)
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(manifestName))
            zip.write(json.encodeToString(BackupManifest(encrypted = encrypted)).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            val entryName = if (encrypted) encryptedPayloadName else payloadName
            val entryContent = if (encrypted) BackupCrypto.encrypt(content, password.orEmpty()) else content
            zip.putNextEntry(ZipEntry(entryName))
            zip.write(entryContent.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }

    fun read(input: InputStream, password: String?): BackupPayload {
        val entries = readEntries(input)
        val manifestText = entries[manifestName] ?: throw IllegalArgumentException("备份缺少 manifest.json")
        val manifest = json.decodeFromString<BackupManifest>(manifestText)
        if (manifest.schemaVersion != 1) {
            throw IllegalArgumentException("不支持的备份版本：${manifest.schemaVersion}")
        }
        val payloadText = if (manifest.encrypted) {
            val encrypted = entries[encryptedPayloadName] ?: throw IllegalArgumentException("备份缺少加密内容")
            if (password.isNullOrBlank()) throw IllegalArgumentException("该备份需要密码")
            BackupCrypto.decrypt(encrypted, password)
        } else {
            entries[payloadName] ?: throw IllegalArgumentException("备份缺少数据内容")
        }
        return BackupSerializer.decode(payloadText)
    }

    private fun readEntries(input: InputStream): Map<String, String> {
        val result = mutableMapOf<String, String>()
        var total = 0
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.isDirectory) continue
                val bytes = zip.readBytes()
                total += bytes.size
                if (total > 50 * 1024 * 1024) {
                    throw IllegalArgumentException("备份文件过大")
                }
                result[entry.name] = bytes.toString(Charsets.UTF_8)
                zip.closeEntry()
            }
        }
        return result
    }
}