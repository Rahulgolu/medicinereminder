package com.rkg.medicinereminder.feature_scan.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.usecase.AddMedicineUseCase
import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConfirmScanUiState(
    val medicines: List<ExtractedMedicine> = emptyList(),
    val isSaving: Boolean = false,
    val allSaved: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ConfirmExtractedMedsViewModel @Inject constructor(
    private val scanResultHolder: ScanResultHolder,
    private val addMedicineUseCase: AddMedicineUseCase   // reused directly from feature_medicine — no duplicated save logic
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ConfirmScanUiState(medicines = scanResultHolder.extractedMedicines.value)
    )
    val uiState: StateFlow<ConfirmScanUiState> = _uiState.asStateFlow()

    fun onNameChange(index: Int, value: String) = updateItem(index) { it.copy(name = value) }
    fun onDosageChange(index: Int, value: String) = updateItem(index) { it.copy(dosage = value) }
    fun onWithFoodChange(index: Int, value: Boolean) = updateItem(index) { it.copy(withFood = value) }

    fun onRemove(index: Int) {
        _uiState.update { it.copy(medicines = it.medicines.toMutableList().apply { removeAt(index) }) }
    }

    private fun updateItem(index: Int, transform: (ExtractedMedicine) -> ExtractedMedicine) {
        _uiState.update { state ->
            val updated = state.medicines.toMutableList()
            updated[index] = transform(updated[index])
            state.copy(medicines = updated)
        }
    }

    fun onSaveAll() {
        val medicines = _uiState.value.medicines
        if (medicines.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No medicines to save") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            var failureMessage: String? = null
            medicines.forEach { extracted ->
                val result = addMedicineUseCase(
                    Medicine(
                        name = extracted.name,
                        dosage = extracted.dosage,
                        timesPerDay = extracted.doseTimes.size,
                        doseTimes = extracted.doseTimes,
                        withFood = extracted.withFood
                    )
                )
                result.onFailure { e -> failureMessage = e.message }
            }

            scanResultHolder.clear()

            if (failureMessage == null) {
                _uiState.update { it.copy(isSaving = false, allSaved = true) }
            } else {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Some medicines failed to save: $failureMessage") }
            }
        }
    }
}