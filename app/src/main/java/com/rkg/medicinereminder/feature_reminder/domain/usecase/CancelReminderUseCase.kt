package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class CancelReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend operator fun invoke(medicineId: Long) {
        repository.deleteRemindersForMedicine(medicineId)
        // Note: cancelling individual system alarms by medicineId needs their reminder IDs —
        // handled inside ReminderRepositoryImpl before deletion (see Data layer below)
    }
}