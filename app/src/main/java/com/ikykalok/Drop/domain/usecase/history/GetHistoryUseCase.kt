package com.ikykalok.Drop.domain.usecase.history

import com.ikykalok.Drop.data.local.entity.ConversionHistoryEntity
import com.ikykalok.Drop.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    operator fun invoke(): Flow<List<ConversionHistoryEntity>> {
        return repository.getAllHistory()
    }
}
