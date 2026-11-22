package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.PatientDose
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class GetPatientDosesUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(patientId: String): Result<List<PatientDose>> =
        repository.getPatientDoses(patientId)
}