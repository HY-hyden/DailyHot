package com.hongyang.dailyhot.data.settings

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hongyang.dailyhot.data.remote.AiSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aiSettingsDataStore by preferencesDataStore("ai_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val baseUrl = stringPreferencesKey("base_url")
        val model = stringPreferencesKey("model")
        val temperature = doublePreferencesKey("temperature")
        val maxTokens = intPreferencesKey("max_tokens")
    }

    val settings: Flow<AiSettings> = context.aiSettingsDataStore.data.map { preferences ->
        AiSettings(
            baseUrl = preferences[Keys.baseUrl].orEmpty(),
            model = preferences[Keys.model].orEmpty(),
            temperature = preferences[Keys.temperature] ?: 0.3,
            maxTokens = preferences[Keys.maxTokens] ?: 1200
        )
    }

    suspend fun save(settings: AiSettings) {
        context.aiSettingsDataStore.edit { preferences ->
            preferences[Keys.baseUrl] = settings.baseUrl.trim()
            preferences[Keys.model] = settings.model.trim()
            preferences[Keys.temperature] = settings.temperature
            preferences[Keys.maxTokens] = settings.maxTokens
        }
    }
}