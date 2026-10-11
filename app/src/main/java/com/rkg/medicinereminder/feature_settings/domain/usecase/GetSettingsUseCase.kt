package com.rkg.medicinereminder.feature_settings.domain.usecase

import com.rkg.medicinereminder.feature_settings.domain.model.AppSettings
import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<AppSettings> = repository.getSettings()
}