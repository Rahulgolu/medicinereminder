package com.rkg.medicinereminder.feature_refill.domain.usecase

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.model.RefillStatus
import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AddPillsUseCase @Inject constructor(
    private val repository: StockRepository,
    private val notifier: RefillNotifier
) {
    suspend operator fun invoke(medicineId: Long, added: Int): Result<Unit> {
        if (added !in 1..PillStock.MAX_PILLS) {
            return Result.failure(
                IllegalArgumentException("Enter a number of pills between 1 and ${PillStock.MAX_PILLS}")
            )
        }
        return try {
            val updated = repository.addPills(medicineId, added)
            if (updated == null) {
                Result.failure(IllegalStateException("Pill tracking is not set up for this medicine"))
            } else {
                if (updated.status == RefillStatus.OK) notifier.clear(medicineId)
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}