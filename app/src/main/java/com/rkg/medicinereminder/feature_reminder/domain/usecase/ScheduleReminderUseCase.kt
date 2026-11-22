package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import javax.inject.Inject

class ScheduleReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val doseSyncGateway: DoseSyncGateway
) {
    suspend operator fun invoke(reminder: DoseReminder): Result<Long> {
        return try {
            val id = repository.addReminder(reminder)
            val savedReminder = reminder.copy(id = id)
            alarmScheduler.schedule(savedReminder)
            doseSyncGateway.onDoseChanged(savedReminder)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}