package com.rkg.medicinereminder.feature_refill.domain.usecase

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.model.RefillStatus
import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class SaveStockUseCase @Inject constructor(
    private val repository: StockRepository,
    private val notifier: RefillNotifier
) {
    /** [pillCount] null means "stop tracking this medicine". */
    suspend operator fun invoke(medicineId: Long, pillCount: Int?, refillThreshold: Int): Result<Unit> {
        if (pillCount != null) {
            if (pillCount !in 0..PillStock.MAX_PILLS) {
                return Result.failure(
                    IllegalArgumentException("Pill count must be between 0 and ${PillStock.MAX_PILLS}")
                )
            }
            if (refillThreshold !in 1..PillStock.MAX_PILLS) {
                return Result.failure(IllegalArgumentException("The refill alert level must be at least 1"))
            }
        }
        return try {
            if (pillCount == null) {
                repository.remove(medicineId)
                notifier.clear(medicineId)
            } else {
                val stock = PillStock(medicineId, pillCount, refillThreshold)
                repository.save(stock)
                if (stock.status == RefillStatus.OK) notifier.clear(medicineId)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}