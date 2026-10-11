package com.rkg.medicinereminder.feature_settings.domain.usecase

import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateSnoozeDurationUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(minutes: Int) = repository.updateSnoozeDuration(minutes)
}
