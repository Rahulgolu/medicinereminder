package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.FamilySession
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFamilySessionUseCase @Inject constructor(private val repository: FamilyRepository) {
    operator fun invoke(): Flow<FamilySession?> = repository.observeSession()
}