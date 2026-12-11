package com.ikykalok.Drop.di

import com.ikykalok.Drop.data.repository.FavoriteRepositoryImpl
import com.ikykalok.Drop.data.repository.HistoryRepositoryImpl
import com.ikykalok.Drop.data.repository.RoomBookmarkRepository
import com.ikykalok.Drop.domain.repository.BookmarkRepository
import com.ikykalok.Drop.domain.repository.FavoriteRepository
import com.ikykalok.Drop.domain.repository.HistoryRepository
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
    abstract fun bindHistoryRepository(
        impl: HistoryRepositoryImpl
    ): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        impl: FavoriteRepositoryImpl
    ): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(
        impl: RoomBookmarkRepository
    ): BookmarkRepository
}
