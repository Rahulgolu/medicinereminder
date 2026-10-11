package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import javax.inject.Inject

class GetMedicineByIdUseCase @Inject constructor(
    private val repository: MedicineRepository
) {
    suspend operator fun invoke(id: Long): Medicine? = repository.getMedicineById(id)
}