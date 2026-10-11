package com.rkg.medicinereminder.feature_medicine.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val timesPerDay: Int,
    val doseTimesCsv: String,
    val withFood: Boolean,
    val imageUri: String? = null,
    val startDate: Long = 0L
)