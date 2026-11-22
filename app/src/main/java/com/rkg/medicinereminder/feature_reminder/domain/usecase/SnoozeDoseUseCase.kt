package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import javax.inject.Inject

class SnoozeDoseUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val doseSyncGateway: DoseSyncGateway
) {
    suspend operator fun invoke(reminderId: Long, snoozeMinutes: Int = 10): Result<Unit> {
        val reminder = repository.getReminderById(reminderId)
            ?: return Result.failure(IllegalStateException("Reminder not found"))

        repository.updateReminderStatus(reminderId, DoseStatus.SNOOZED)
        doseSyncGateway.onDoseChanged(reminder.copy(status = DoseStatus.SNOOZED))

        val newTime = System.currentTimeMillis() + snoozeMinutes * 60_000L
        alarmScheduler.schedule(reminder.copy(scheduledTimeMillis = newTime))
        return Result.success(Unit)
    }
}