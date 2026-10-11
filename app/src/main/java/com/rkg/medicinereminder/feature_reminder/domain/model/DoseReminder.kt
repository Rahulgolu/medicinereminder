package com.rkg.medicinereminder.feature_reminder.domain.model

data class DoseReminder(
    val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTimeMillis: Long,
    val status: DoseStatus = DoseStatus.PENDING
)