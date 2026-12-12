package com.rkg.medicinereminder.feature_refill.domain.notification

interface RefillNotifier {
    fun notifyLow(medicineId: Long, medicineName: String, pillsLeft: Int)
    fun notifyEmpty(medicineId: Long, medicineName: String)
    fun clear(medicineId: Long)
}