package com.hongyang.dailyhot.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class SecretStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences("dailyhot_secrets", Context.MODE_PRIVATE)

    suspend fun saveApiKey(value: String) = saveSecret(KEY_AI_API, value)
    suspend fun readApiKey(): String? = readSecret(KEY_AI_API)
    suspend fun saveSearchApiKey(value: String) = saveSecret(KEY_SEARCH_API, value)
    suspend fun readSearchApiKey(): String? = readSecret(KEY_SEARCH_API)

    suspend fun clear() = withContext(Dispatchers.IO) {
        preferences.edit().remove(KEY_AI_API).remove(KEY_SEARCH_API).apply()
    }

    private suspend fun saveSecret(preferenceKey: String, value: String) = withContext(Dispatchers.IO) {
        if (value.isBlank()) {
            preferences.edit().remove(preferenceKey).apply()
            return@withContext
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val payload = Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        preferences.edit().putString(preferenceKey, payload).apply()
    }

    private suspend fun readSecret(preferenceKey: String): String? = withContext(Dispatchers.IO) {
        val payload = preferences.getString(preferenceKey, null) ?: return@withContext null
        runCatching {
            val parts = payload.split(":", limit = 2)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP))
            )
            String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEY_ALIAS = "dailyhot_api_key"
        const val KEY_AI_API = "api_key"
        const val KEY_SEARCH_API = "search_api_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}