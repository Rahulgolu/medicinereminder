package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class UnlinkFamilyMemberUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(linkId: String): Result<Unit> = repository.unlink(linkId)
}