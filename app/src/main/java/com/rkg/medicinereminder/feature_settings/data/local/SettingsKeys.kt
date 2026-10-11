package com.rkg.medicinereminder.feature_settings.data.local

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsKeys {
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val NOTIFICATION_SOUND_URI = stringPreferencesKey("notification_sound_uri")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val SNOOZE_DURATION_MINUTES = intPreferencesKey("snooze_duration_minutes")
}
