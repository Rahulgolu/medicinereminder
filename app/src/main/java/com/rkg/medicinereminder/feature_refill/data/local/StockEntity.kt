package com.rkg.medicinereminder.feature_refill.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.rkg.medicinereminder.feature_medicine.data.local.MedicineEntity

@Entity(
    tableName = "medicine_stock",
    foreignKeys = [
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE   // deleting a medicine deletes its stock row
        )
    ]
)
data class StockEntity(
    @PrimaryKey val medicineId: Long,
    val pillCount: Int,
    val refillThreshold: Int
)