package com.rkg.medicinereminder.feature_medicine.domain.usecase

import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllMedicinesUseCase @Inject constructor(
    private val repository: MedicineRepository
) {
    operator fun invoke(): Flow<List<Medicine>> = repository.getAllMedicines()
}