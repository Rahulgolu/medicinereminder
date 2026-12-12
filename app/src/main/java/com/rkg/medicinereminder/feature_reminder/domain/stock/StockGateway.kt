package com.rkg.medicinereminder.feature_reminder.domain.stock

/** Reminder's view of "pill stock". The refill feature implements it, so reminder never imports refill. */
interface StockGateway {
    suspend fun onDoseTaken(medicineId: Long, medicineName: String)
}