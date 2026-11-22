package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.feature_reminder.domain.model.DaySummary
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.model.HistoryDose
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** Pure function: groups doses by local calendar day, using each dose's effective status. */
class BuildDoseHistoryUseCase @Inject constructor() {

    operator fun invoke(
        reminders: List<DoseReminder>,
        nowMillis: Long,
        zone: ZoneId
    ): Map<LocalDate, DaySummary> = reminders
            .map { reminder ->
                HistoryDose(
                    id = reminder.id,
                    medicineName = reminder.medicineName,
                    dosage = reminder.dosage,
                    scheduledTimeMillis = reminder.scheduledTimeMillis,
                    status = reminder.effectiveStatus(nowMillis)
                )
            }
            .groupBy { Instant.ofEpochMilli(it.scheduledTimeMillis).atZone(zone).toLocalDate() }
            .mapValues { (date, doses) -> DaySummary(date, doses.sortedBy { it.scheduledTimeMillis }) }
}