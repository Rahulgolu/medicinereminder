package com.rkg.medicinereminder.feature_settings.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.rkg.medicinereminder.feature_settings.data.local.SettingsKeys
import com.rkg.medicinereminder.feature_settings.domain.model.AppLanguage
import com.rkg.medicinereminder.feature_settings.domain.model.AppSettings
import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override fun getSettings(): Flow<AppSettings> =
        dataStore.data.map { prefs ->
            AppSettings(
                language = AppLanguage.entries.find {
                    it.code == prefs[SettingsKeys.LANGUAGE_CODE]
                } ?: AppLanguage.ENGLISH,
                notificationSoundUri = prefs[SettingsKeys.NOTIFICATION_SOUND_URI],
                vibrationEnabled = prefs[SettingsKeys.VIBRATION_ENABLED] ?: true,
                snoozeDurationMinutes = prefs[SettingsKeys.SNOOZE_DURATION_MINUTES] ?: 10
            )
        }

    override suspend fun updateLanguage(language: AppLanguage) {
        dataStore.edit { prefs -> prefs[SettingsKeys.LANGUAGE_CODE] = language.code }
    }

    override suspend fun updateNotificationSound(uri: String?) {
        dataStore.edit { prefs ->
            if (uri != null) prefs[SettingsKeys.NOTIFICATION_SOUND_URI] = uri
            else prefs.remove(SettingsKeys.NOTIFICATION_SOUND_URI)
        }
    }

    override suspend fun updateVibration(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[SettingsKeys.VIBRATION_ENABLED] = enabled }
    }

    override suspend fun updateSnoozeDuration(minutes: Int) {
        dataStore.edit { prefs -> prefs[SettingsKeys.SNOOZE_DURATION_MINUTES] = minutes }
    }
}
