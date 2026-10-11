package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class ScheduleReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend operator fun invoke(reminder: DoseReminder): Result<Long> {
        return try {
            val id = repository.addReminder(reminder)
            val savedReminder = reminder.copy(id = id)
            alarmScheduler.schedule(savedReminder)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}