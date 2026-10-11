package com.rkg.medicinereminder.feature_settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.core.util.VibrationHelper
import com.rkg.medicinereminder.feature_reminder.data.alarm.ReminderNotificationHelper
import com.rkg.medicinereminder.feature_settings.domain.model.AppLanguage
import com.rkg.medicinereminder.feature_settings.domain.model.AppSettings
import com.rkg.medicinereminder.feature_settings.domain.usecase.CheckBatteryOptimizationUseCase
import com.rkg.medicinereminder.feature_settings.domain.usecase.GetSettingsUseCase
import com.rkg.medicinereminder.feature_settings.domain.usecase.UpdateLanguageUseCase
import com.rkg.medicinereminder.feature_settings.domain.usecase.UpdateSnoozeDurationUseCase
import com.rkg.medicinereminder.feature_settings.domain.usecase.UpdateVibrationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isBatteryOptimized: Boolean = true,
    val isLoading: Boolean = true,
    val testNotificationSent: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateLanguageUseCase: UpdateLanguageUseCase,
    private val updateVibrationUseCase: UpdateVibrationUseCase,
    private val updateSnoozeDurationUseCase: UpdateSnoozeDurationUseCase,
    private val checkBatteryOptimizationUseCase: CheckBatteryOptimizationUseCase,
    private val notificationHelper: ReminderNotificationHelper,
    private val vibrationHelper: VibrationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        getSettingsUseCase()
            .onEach { settings ->
                _uiState.update { it.copy(settings = settings, isLoading = false) }
            }
            .launchIn(viewModelScope)

        refreshBatteryStatus()
    }

    fun onLanguageChange(language: AppLanguage) {
        viewModelScope.launch {
            updateLanguageUseCase(language)
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(language.code)
            )
        }
    }

    fun onVibrationChange(enabled: Boolean) {
        viewModelScope.launch {
            updateVibrationUseCase(enabled)
            if (enabled) {
                vibrationHelper.vibrateOneShot(400L)
            } else {
                vibrationHelper.stopVibration()
            }
        }
    }

    fun onSnoozeDurationChange(minutes: Int) {
        viewModelScope.launch { updateSnoozeDurationUseCase(minutes) }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            notificationHelper.showReminderNotification(
                reminderId = 99999L,
                medicineName = "Sample Medicine (Test)",
                dosage = "1 Tablet • 500mg"
            )
            _uiState.update { it.copy(testNotificationSent = true) }
        }
    }

    fun clearTestNotificationMessage() {
        _uiState.update { it.copy(testNotificationSent = false) }
    }

    fun refreshBatteryStatus() {
        _uiState.update { it.copy(isBatteryOptimized = !checkBatteryOptimizationUseCase()) }
    }
}
