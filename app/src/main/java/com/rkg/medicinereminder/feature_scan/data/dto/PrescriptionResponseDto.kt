package com.rkg.medicinereminder.feature_scan.data.dto

data class PrescriptionResponseDto(
    val medicines: List<ExtractedMedicineDto>
)

data class ExtractedMedicineDto(
    val name: String?,
    val dosage: String?,
    val doseTimes: List<String>?,   // e.g. ["08:00", "20:00"]
    val withFood: Boolean?
)