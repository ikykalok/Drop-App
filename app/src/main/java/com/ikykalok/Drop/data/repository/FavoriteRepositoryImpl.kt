package com.ikykalok.Drop.data.repository

import com.ikykalok.Drop.data.local.dao.FavoriteDao
import com.ikykalok.Drop.data.local.entity.FavoriteEntity
import com.ikykalok.Drop.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoriteRepository {
    override fun getFavorites(): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavorites()
    }

    override suspend fun toggleFavorite(conversionTypeId: String) {
        favoriteDao.toggleFavorite(conversionTypeId)
    }

    override fun isFavorite(conversionTypeId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(conversionTypeId)
    }
}
