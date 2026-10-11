package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class MarkDoseTakenUseCase @Inject constructor(
    private val repository: ReminderRepository
) {
    suspend operator fun invoke(reminderId: Long) {
        repository.updateReminderStatus(reminderId, DoseStatus.TAKEN)
    }
}