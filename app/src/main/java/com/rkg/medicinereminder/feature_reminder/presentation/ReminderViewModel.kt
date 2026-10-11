package com.rkg.medicinereminder.feature_reminder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_reminder.domain.usecase.MarkDoseTakenUseCase
import com.rkg.medicinereminder.feature_reminder.domain.usecase.SnoozeDoseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReminderUiState(val isActionComplete: Boolean = false)

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val markDoseTakenUseCase: MarkDoseTakenUseCase,
    private val snoozeDoseUseCase: SnoozeDoseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    fun onMarkTaken(reminderId: Long) {
        viewModelScope.launch {
            markDoseTakenUseCase(reminderId)
            _uiState.update { it.copy(isActionComplete = true) }
        }
    }

    fun onSnooze(reminderId: Long) {
        viewModelScope.launch {
            snoozeDoseUseCase(reminderId)
            _uiState.update { it.copy(isActionComplete = true) }
        }
    }
}