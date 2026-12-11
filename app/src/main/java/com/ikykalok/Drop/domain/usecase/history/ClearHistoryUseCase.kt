package com.ikykalok.Drop.domain.usecase.history

import com.ikykalok.Drop.domain.repository.HistoryRepository
import javax.inject.Inject

class ClearHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke() {
        repository.clearAllHistory()
    }
}
