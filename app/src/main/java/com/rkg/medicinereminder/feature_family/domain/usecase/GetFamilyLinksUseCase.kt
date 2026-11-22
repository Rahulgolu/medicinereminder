package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.FamilyLink
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class GetFamilyLinksUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(): Result<List<FamilyLink>> = repository.getLinks()
}