package com.rkg.medicinereminder.feature_refill.domain.usecase

import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import javax.inject.Inject

class ConsumePillUseCase @Inject constructor(
    private val repository: StockRepository,
    private val notifier: RefillNotifier
) {
    /** Called when a dose is taken: uses up one pill and alerts when the level is crossed. */
    suspend operator fun invoke(medicineId: Long, medicineName: String) {
        val change = repository.consumeOne(medicineId) ?: return   // not tracked, or already empty

        when {
            change.after == 0 ->
                notifier.notifyEmpty(medicineId, medicineName)
            // Alert only on the dose that crosses the level, so the user is not nagged on every dose.
            change.before > change.threshold && change.after <= change.threshold ->
                notifier.notifyLow(medicineId, medicineName, change.after)
        }
    }
}