package com.rkg.medicinereminder.feature_medicine.presentation

import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine

data class MedicineListUiState(
    val medicines: List<Medicine> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)