package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.FamilyLink
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class AcceptInviteUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(code: String): Result<FamilyLink> {
        val cleaned = code.trim().uppercase()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter the invite code"))
        }
        return repository.acceptInvite(cleaned)
    }
}