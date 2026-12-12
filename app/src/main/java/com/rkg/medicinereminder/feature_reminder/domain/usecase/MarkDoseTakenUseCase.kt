package com.rkg.medicinereminder.feature_reminder.domain.usecase

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import com.rkg.medicinereminder.feature_reminder.domain.stock.StockGateway
import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import javax.inject.Inject

class MarkDoseTakenUseCase @Inject constructor(
    private val repository: ReminderRepository,
    private val doseSyncGateway: DoseSyncGateway,
    private val stockGateway: StockGateway
) {
    suspend operator fun invoke(reminderId: Long) {
        val reminder = repository.getReminderById(reminderId) ?: return
        // Already counted: a second tap must never use up a second pill.
        if (reminder.status == DoseStatus.TAKEN) return

        repository.updateReminderStatus(reminderId, DoseStatus.TAKEN)
        doseSyncGateway.onDoseChanged(reminder.copy(status = DoseStatus.TAKEN))
        stockGateway.onDoseTaken(reminder.medicineId, reminder.medicineName)
    }
}