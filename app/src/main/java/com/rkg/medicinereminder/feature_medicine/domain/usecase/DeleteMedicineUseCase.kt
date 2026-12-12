package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import com.rkg.medicinereminder.feature_reminder.domain.usecase.CancelReminderUseCase
import javax.inject.Inject

class DeleteMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val cancelReminderUseCase: CancelReminderUseCase,
    private val refillNotifier: RefillNotifier
) {
    suspend operator fun invoke(id: Long) {
        cancelReminderUseCase(id)
        refillNotifier.clear(id)
        repository.deleteMedicine(id)   // the stock row goes with it (foreign key cascade)
    }
}
