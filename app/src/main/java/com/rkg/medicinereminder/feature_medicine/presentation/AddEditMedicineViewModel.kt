package com.rkg.medicinereminder.feature_medicine.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.usecase.AddMedicineUseCase
import com.rkg.medicinereminder.feature_medicine.domain.usecase.GetMedicineByIdUseCase
import com.rkg.medicinereminder.feature_medicine.domain.usecase.UpdateMedicineUseCase
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.usecase.GetStockUseCase
import com.rkg.medicinereminder.feature_refill.domain.usecase.SaveStockUseCase
import com.rkg.medicinereminder.feature_refill.presentation.StockFormState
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
    private val getStockUseCase: GetStockUseCase,
    private val saveStockUseCase: SaveStockUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditMedicineUiState())
    val uiState: StateFlow<AddEditMedicineUiState> = _uiState.asStateFlow()

    private val _stockForm = MutableStateFlow(StockFormState())
    val stockForm: StateFlow<StockFormState> = _stockForm.asStateFlow()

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
                getStockUseCase(medicineId)?.let { stock ->
                    _stockForm.value = StockFormState(
                        tracking = true,
                        pillCountText = stock.pillCount.toString(),
                        thresholdText = stock.refillThreshold.toString()
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onDosageChange(value: String) = _uiState.update { it.copy(dosage = value) }

    fun onTimesPerDayChange(value: Int) = _uiState.update { it.copy(timesPerDay = value) }
    fun onDoseTimesTextChange(value: String) = _uiState.update { it.copy(doseTimesText = value) }

    @RequiresApi(Build.VERSION_CODES.O)
    fun onAddDoseTime(time: LocalTime) = _uiState.update {
        val newList = (it.doseTimes + time).sorted()
        it.copy(
            doseTimes = newList,
            doseTimesText = newList.joinToString(",") { t -> t.toString() }
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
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

    // The two stock boxes accept digits only, at most four of them.
    fun onPillCountChange(value: String) {
        if (value.length <= 4 && value.all(Char::isDigit)) _stockForm.update { it.copy(pillCountText = value) }
    }

    fun onTrackingChange(enabled: Boolean) = _stockForm.update { it.copy(tracking = enabled) }

    fun onThresholdChange(value: String) {
        if (value.length <= 4 && value.all(Char::isDigit)) _stockForm.update { it.copy(thresholdText = value) }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun onSave() {
        val state = _uiState.value

        if (state.doseTimes.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please add at least one dose time") }
            return
        }

        val form = _stockForm.value
// Switch off means "do not track": a null count makes SaveStockUseCase remove any old stock row.
        val pillCount: Int? = if (form.tracking) form.pillCountText.toIntOrNull() else null
        val threshold: Int? = form.thresholdText.toIntOrNull()
        if (form.tracking) {
            if (pillCount == null) {
                _uiState.update { it.copy(errorMessage = "Enter how many pills you have") }
                return
            }
            if (threshold == null || threshold !in 1..PillStock.MAX_PILLS) {
                _uiState.update { it.copy(errorMessage = "Enter how many pills should trigger a refill reminder (1 or more)") }
                return
            }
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

            val savedId = result.getOrNull()
            if (savedId == null) {
                _uiState.update { it.copy(isSaving = false, errorMessage = result.exceptionOrNull()?.message) }
                return@launch
            }

            saveStockUseCase(savedId, pillCount, threshold ?: PillStock.DEFAULT_THRESHOLD)
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e ->
                    Log.w("AddEditMedicine", "Stock not saved", e)
                    // The medicine itself is saved. Remember its id so pressing Save again
                    // updates it instead of adding a duplicate.
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            id = savedId,
                            errorMessage = "Medicine saved, but pill tracking could not be saved: ${e.message}"
                        )
                    }
                }
        }
    }
}