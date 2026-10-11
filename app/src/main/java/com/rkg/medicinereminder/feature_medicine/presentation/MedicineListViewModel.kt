package com.rkg.medicinereminder.feature_medicine.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_medicine.domain.usecase.DeleteMedicineUseCase
import com.rkg.medicinereminder.feature_medicine.domain.usecase.GetAllMedicinesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicineListViewModel @Inject constructor(
    private val getAllMedicinesUseCase: GetAllMedicinesUseCase,
    private val deleteMedicineUseCase: DeleteMedicineUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineListUiState())
    val uiState: StateFlow<MedicineListUiState> = _uiState.asStateFlow()

    init {
        getAllMedicinesUseCase()
            .onEach { medicines -> _uiState.update { it.copy(medicines = medicines, isLoading = false) } }
            .catch { e -> _uiState.update { it.copy(errorMessage = e.message, isLoading = false) } }
            .launchIn(viewModelScope)
    }

    fun onDeleteMedicine(id: Long) {
        viewModelScope.launch { deleteMedicineUseCase(id) }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}