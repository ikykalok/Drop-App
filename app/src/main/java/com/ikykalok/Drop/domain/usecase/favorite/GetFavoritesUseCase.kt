package com.ikykalok.Drop.domain.usecase.favorite

import com.ikykalok.Drop.data.local.entity.FavoriteEntity
import com.ikykalok.Drop.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<FavoriteEntity>> {
        return repository.getFavorites()
    }
}
