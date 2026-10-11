package com.rkg.medicinereminder.feature_settings.domain.model

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    SPANISH("es", "Español"),
    BENGALI("bn", "বাংলা")
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val notificationSoundUri: String? = null,   // null = system default alarm sound
    val vibrationEnabled: Boolean = true,
    val snoozeDurationMinutes: Int = 10
)
