package com.hongyang.dailyhot.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.followDataStore by preferencesDataStore("follow_keywords")

@Singleton
class FollowKeywordRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val keywordsKey = stringSetPreferencesKey("keywords")

    val keywords: Flow<List<String>> = context.followDataStore.data.map { preferences ->
        preferences[keywordsKey].orEmpty().sorted()
    }

    suspend fun add(keyword: String) {
        val value = keyword.trim()
        if (value.isEmpty()) return
        context.followDataStore.edit { preferences ->
            preferences[keywordsKey] = preferences[keywordsKey].orEmpty() + value
        }
    }

    suspend fun remove(keyword: String) {
        context.followDataStore.edit { preferences ->
            preferences[keywordsKey] = preferences[keywordsKey].orEmpty() - keyword
        }
    }
}