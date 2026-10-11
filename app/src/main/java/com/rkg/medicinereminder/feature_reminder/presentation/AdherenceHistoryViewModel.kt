package com.rkg.medicinereminder.feature_reminder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AdherenceUiState(
    val reminders: List<DoseReminder> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class AdherenceHistoryViewModel @Inject constructor(
    repository: ReminderRepository
) : ViewModel() {

    val uiState: StateFlow<AdherenceUiState> = repository.getAllReminders()
        .map { AdherenceUiState(reminders = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdherenceUiState())
}