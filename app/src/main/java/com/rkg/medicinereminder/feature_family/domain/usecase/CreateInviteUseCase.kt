package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.InviteCode
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import javax.inject.Inject

class CreateInviteUseCase @Inject constructor(private val repository: FamilyRepository) {
    suspend operator fun invoke(): Result<InviteCode> = repository.createInvite()
}