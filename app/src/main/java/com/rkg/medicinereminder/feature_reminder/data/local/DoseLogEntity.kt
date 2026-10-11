package com.rkg.medicinereminder.feature_reminder.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.rkg.medicinereminder.feature_medicine.data.local.MedicineEntity

@Entity(
    tableName = "dose_logs",
    foreignKeys = [
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE   // deleting a medicine auto-deletes its reminders
        )
    ]
)
data class DoseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTimeMillis: Long,
    val status: String   // stored as String, mapped to/from DoseStatus enum
)