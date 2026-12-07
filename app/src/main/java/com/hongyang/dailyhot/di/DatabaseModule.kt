package com.hongyang.dailyhot.di

import android.content.Context
import androidx.room.Room
import com.hongyang.dailyhot.data.local.DailyHotDatabase
import com.hongyang.dailyhot.data.local.dao.AiDao
import com.hongyang.dailyhot.data.local.dao.FavoriteDao
import com.hongyang.dailyhot.data.local.dao.HotlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DailyHotDatabase =
        Room.databaseBuilder(context, DailyHotDatabase::class.java, "dailyhot.db").build()

    @Provides
    fun provideHotlistDao(database: DailyHotDatabase): HotlistDao = database.hotlistDao()

    @Provides
    fun provideFavoriteDao(database: DailyHotDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideAiDao(database: DailyHotDatabase): AiDao = database.aiDao()
}