package com.rkg.medicinereminder.feature_settings.domain.repository

import com.rkg.medicinereminder.feature_settings.domain.model.AppLanguage
import com.rkg.medicinereminder.feature_settings.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<AppSettings>
    suspend fun updateLanguage(language: AppLanguage)
    suspend fun updateNotificationSound(uri: String?)
    suspend fun updateVibration(enabled: Boolean)
    suspend fun updateSnoozeDuration(minutes: Int)
}
