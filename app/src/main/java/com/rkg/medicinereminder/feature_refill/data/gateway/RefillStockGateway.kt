package com.rkg.medicinereminder.feature_refill.data.gateway

import android.util.Log
import com.rkg.medicinereminder.feature_refill.domain.usecase.ConsumePillUseCase
import com.rkg.medicinereminder.feature_reminder.domain.stock.StockGateway
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class RefillStockGateway @Inject constructor(
    private val consumePill: ConsumePillUseCase
) : StockGateway {

    override suspend fun onDoseTaken(medicineId: Long, medicineName: String) {
        try {
            consumePill(medicineId, medicineName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Never let a stock problem stop the reminder screen from closing.
            Log.w("RefillStock", "Could not update the pill count", e)
        }
    }
}