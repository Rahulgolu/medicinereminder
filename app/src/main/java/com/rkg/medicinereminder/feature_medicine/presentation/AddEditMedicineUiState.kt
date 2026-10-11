package com.rkg.medicinereminder.feature_medicine.presentation

import java.time.LocalTime

data class AddEditMedicineUiState(
    val id: Long = 0,
    val name: String = "",
    val dosage: String = "",
    val timesPerDay: Int = 1,
    val doseTimes: List<LocalTime> = emptyList(),
    val doseTimesText: String = "",
    val startDate: Long = System.currentTimeMillis(),
    val withFood: Boolean = false,
    val imageUri: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)