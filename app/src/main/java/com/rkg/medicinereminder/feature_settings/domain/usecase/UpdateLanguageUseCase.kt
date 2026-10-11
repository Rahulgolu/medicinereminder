package com.rkg.medicinereminder.feature_settings.domain.usecase

import com.rkg.medicinereminder.feature_settings.domain.model.AppLanguage
import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateLanguageUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(language: AppLanguage) = repository.updateLanguage(language)
}