package com.rkg.medicinereminder.feature_refill.domain.usecase

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveStockUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke(): Flow<Map<Long, PillStock>> = repository.observeAll()
}