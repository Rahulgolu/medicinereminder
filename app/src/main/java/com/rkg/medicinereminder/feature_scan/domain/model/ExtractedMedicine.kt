package com.rkg.medicinereminder.feature_scan.domain.model

import java.time.LocalTime

data class ExtractedMedicine(
    val name: String,
    val dosage: String,
    val doseTimes: List<LocalTime>,
    val withFood: Boolean
)