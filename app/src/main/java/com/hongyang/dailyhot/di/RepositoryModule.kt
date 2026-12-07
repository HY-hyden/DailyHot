package com.hongyang.dailyhot.di

import com.hongyang.dailyhot.data.repository.FavoriteRepositoryImpl
import com.hongyang.dailyhot.data.repository.HotlistRepositoryImpl
import com.hongyang.dailyhot.data.repository.NewsNoteRepositoryImpl
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.repository.NewsNoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindHotlistRepository(impl: HotlistRepositoryImpl): HotlistRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindNewsNoteRepository(impl: NewsNoteRepositoryImpl): NewsNoteRepository
}