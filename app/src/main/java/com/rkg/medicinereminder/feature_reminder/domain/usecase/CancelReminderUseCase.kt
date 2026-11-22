package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CancelReminderUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val doseSyncGateway: DoseSyncGateway
) {
    suspend operator fun invoke(medicineId: Long) {
        // Capture ids BEFORE deleting, so the server can drop the same doses.
        val ids = repository.getRemindersForMedicine(medicineId).first().map { it.id }
        repository.deleteRemindersForMedicine(medicineId)   // also cancels the AlarmManager entries
        doseSyncGateway.onDosesRemoved(ids)
    }
}