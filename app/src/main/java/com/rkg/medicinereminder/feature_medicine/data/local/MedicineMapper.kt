package com.rkg.medicinereminder.feature_medicine.data.local

import android.os.Build
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import java.time.LocalTime

fun MedicineEntity.toDomain(): Medicine =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    Medicine(
        id = id,
        name = name,
        dosage = dosage,
        timesPerDay = timesPerDay,
        doseTimes = doseTimesCsv.split(",").filter { it.isNotBlank() }.map(LocalTime::parse),
        withFood = withFood,
        imageUri = imageUri,
        startDate = startDate
    )
} else {
    TODO("VERSION.SDK_INT < O")
}

fun Medicine.toEntity(): MedicineEntity = MedicineEntity(
    id = id,
    name = name,
    dosage = dosage,
    timesPerDay = timesPerDay,
    doseTimesCsv = doseTimes.joinToString(",")
    { it.toString() },
    withFood = withFood,
    imageUri = imageUri,
    startDate = startDate
)