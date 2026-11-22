package com.rkg.medicinereminder.feature_reminder.data.local

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus

fun DoseLogEntity.toDomain(): DoseReminder = DoseReminder(
    id = id,
    medicineId = medicineId,
    medicineName = medicineName,
    dosage = dosage,
    scheduledTimeMillis = scheduledTimeMillis,
    status = DoseStatus.entries.find { it.name.equals(status, ignoreCase = true) }
        ?: DoseStatus.PENDING
)

fun DoseReminder.toEntity(): DoseLogEntity = DoseLogEntity(
    id = id,
    medicineId = medicineId,
    medicineName = medicineName,
    dosage = dosage,
    scheduledTimeMillis = scheduledTimeMillis,
    status = status.name
)