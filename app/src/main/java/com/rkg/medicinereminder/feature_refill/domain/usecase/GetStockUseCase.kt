package com.rkg.medicinereminder.feature_refill.domain.usecase

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import javax.inject.Inject

class GetStockUseCase @Inject constructor(
    private val repository: StockRepository
) {
    suspend operator fun invoke(medicineId: Long): PillStock? = repository.get(medicineId)
}