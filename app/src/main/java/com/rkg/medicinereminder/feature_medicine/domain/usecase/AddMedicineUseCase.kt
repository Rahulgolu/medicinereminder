package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.usecase.ScheduleReminderUseCase
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class AddMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val scheduleReminderUseCase: ScheduleReminderUseCase
) {
    suspend operator fun invoke(medicine: Medicine): Result<Long> {
        if (medicine.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Medicine name cannot be empty"))
        }
        if (medicine.doseTimes.isEmpty()) {
            return Result.failure(IllegalArgumentException("At least one dose time is required"))
        }
        return try {
            val insertedId = repository.addMedicine(medicine)
            val medicineWithId = medicine.copy(id = insertedId)

            val today = LocalDate.now()
            medicineWithId.doseTimes.forEach { time ->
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
                        medicineId = insertedId,
                        medicineName = medicineWithId.name,
                        dosage = medicineWithId.dosage,
                        scheduledTimeMillis = scheduledMillis
                    )
                )
            }

            Result.success(insertedId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
