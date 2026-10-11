package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class RescheduleAfterBootUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val medicineRepository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler,
    private val scheduleReminderUseCase: ScheduleReminderUseCase
) {
    suspend operator fun invoke() {
        // Reschedule existing pending reminders that are still in the future
        val pending = reminderRepository.getAllPendingReminders()
        pending.forEach { reminder ->
            if (reminder.scheduledTimeMillis > System.currentTimeMillis()) {
                alarmScheduler.schedule(reminder)
            }
        }

        // For any active medicines, ensure next dose reminders are scheduled
        val medicines = try {
            medicineRepository.getAllMedicines().first()
        } catch (e: Exception) {
            emptyList()
        }

        val today = LocalDate.now()
        medicines.forEach { medicine ->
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

                val alreadyScheduled = pending.any {
                    it.medicineId == medicine.id &&
                            Math.abs(it.scheduledTimeMillis - scheduledMillis) < 60_000
                }

                if (!alreadyScheduled) {
                    scheduleReminderUseCase(
                        DoseReminder(
                            medicineId = medicine.id,
                            medicineName = medicine.name,
                            dosage = medicine.dosage,
                            scheduledTimeMillis = scheduledMillis
                        )
                    )
                }
            }
        }
    }
}
