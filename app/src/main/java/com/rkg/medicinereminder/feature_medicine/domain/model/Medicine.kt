package com.rkg.medicinereminder.feature_medicine.domain.model

import java.time.LocalTime

data class Medicine(
    val id: Long = 0,
    val name: String,
    val dosage: String,
    val timesPerDay: Int,
    val doseTimes: List<LocalTime>,
    val withFood: Boolean,
    val imageUri: String? = null,
    val startDate: Long = System.currentTimeMillis()
)