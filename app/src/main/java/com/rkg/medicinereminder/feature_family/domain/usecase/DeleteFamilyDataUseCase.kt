package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class DeleteFamilyDataUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.deleteAccount()
}