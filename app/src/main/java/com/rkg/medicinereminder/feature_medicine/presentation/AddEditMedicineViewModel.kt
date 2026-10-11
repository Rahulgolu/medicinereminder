package com.rkg.medicinereminder.feature_medicine.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.usecase.AddMedicineUseCase
import com.rkg.medicinereminder.feature_medicine.domain.usecase.GetMedicineByIdUseCase
import com.rkg.medicinereminder.feature_medicine.domain.usecase.UpdateMedicineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class AddEditMedicineViewModel @Inject constructor(
    private val addMedicineUseCase: AddMedicineUseCase,
    private val updateMedicineUseCase: UpdateMedicineUseCase,
    private val getMedicineByIdUseCase: GetMedicineByIdUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditMedicineUiState())
    val uiState: StateFlow<AddEditMedicineUiState> = _uiState.asStateFlow()

    private val medicineId: Long = savedStateHandle.get<Long>("medicineId") ?: 0

    init {
        if (medicineId != 0L) {
            viewModelScope.launch {
                getMedicineByIdUseCase(medicineId)?.let { medicine ->
                    _uiState.update {
                        it.copy(
                            id = medicine.id,
                            name = medicine.name,
                            dosage = medicine.dosage,
                            timesPerDay = medicine.timesPerDay,
                            doseTimes = medicine.doseTimes,
                            doseTimesText = medicine.doseTimes.joinToString(",") { t -> t.toString() },
                            startDate = medicine.startDate,
                            withFood = medicine.withFood,
                            imageUri = medicine.imageUri
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onDosageChange(value: String) = _uiState.update { it.copy(dosage = value) }

    fun onTimesPerDayChange(value: Int) = _uiState.update { it.copy(timesPerDay = value) }
    fun onDoseTimesTextChange(value: String) = _uiState.update { it.copy(doseTimesText = value) }
    
    fun onAddDoseTime(time: LocalTime) = _uiState.update {
        val newList = (it.doseTimes + time).sorted()
        it.copy(
            doseTimes = newList,
            doseTimesText = newList.joinToString(",") { t -> t.toString() }
        ) 
    }

    fun onRemoveDoseTime(time: LocalTime) = _uiState.update {
        val newList = it.doseTimes - time
        it.copy(
            doseTimes = newList,
            doseTimesText = newList.joinToString(",") { t -> t.toString() }
        ) 
    }

    fun onStartDateChange(value: Long) = _uiState.update { it.copy(startDate = value) }
    fun onWithFoodChange(value: Boolean) = _uiState.update { it.copy(withFood = value) }
    fun onImageChange(uri: String?) = _uiState.update { it.copy(imageUri = uri) }

    fun onSave() {
        val state = _uiState.value
        
        if (state.doseTimes.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please add at least one dose time") }
            return
        }

        val medicine = Medicine(
            id = state.id,
            name = state.name.trim(),
            dosage = state.dosage.trim(),
            timesPerDay = state.doseTimes.size,
            doseTimes = state.doseTimes,
            withFood = state.withFood,
            imageUri = state.imageUri,
            startDate = state.startDate
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (state.id == 0L) {
                addMedicineUseCase(medicine)
            } else {
                updateMedicineUseCase(medicine).map { state.id }
            }

            result
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, errorMessage = e.message) } }
        }
    }
}