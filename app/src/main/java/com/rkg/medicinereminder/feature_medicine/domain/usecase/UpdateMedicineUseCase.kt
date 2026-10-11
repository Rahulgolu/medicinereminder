package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.usecase.CancelReminderUseCase
import com.rkg.medicinereminder.feature_reminder.domain.usecase.ScheduleReminderUseCase
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class UpdateMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val cancelReminderUseCase: CancelReminderUseCase,
    private val scheduleReminderUseCase: ScheduleReminderUseCase
) {
    suspend operator fun invoke(medicine: Medicine): Result<Unit> {
        if (medicine.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Medicine name cannot be empty"))
        }

        return try {
            // Cancel all existing alarms for this medicine first — dose times may have
            // changed, and stale alarms would otherwise still fire at the old times.
            cancelReminderUseCase(medicine.id)

            repository.updateMedicine(medicine)

            val today = LocalDate.now()
            medicine.doseTimes.forEach { time ->
                var scheduledMillis = today.atTime(time)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()

                if (scheduledMillis <= System.currentTimeMillis()) {
                    scheduledMillis = today.plusDays(1).atTime(time)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                }

                scheduleReminderUseCase(
                    DoseReminder(
                        medicineId = medicine.id,
                        medicineName = medicine.name,
                        dosage = medicine.dosage,
                        scheduledTimeMillis = scheduledMillis
                    )
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
