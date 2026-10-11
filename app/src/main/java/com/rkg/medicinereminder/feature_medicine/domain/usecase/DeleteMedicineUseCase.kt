package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import com.rkg.medicinereminder.feature_reminder.domain.usecase.CancelReminderUseCase
import javax.inject.Inject

class DeleteMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val cancelReminderUseCase: CancelReminderUseCase
) {
    suspend operator fun invoke(id: Long) {
        cancelReminderUseCase(id)
        repository.deleteMedicine(id)
    }
}
