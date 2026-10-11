package com.rkg.medicinereminder.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rkg.medicinereminder.feature_medicine.data.local.MedicineDao
import com.rkg.medicinereminder.feature_medicine.data.local.MedicineEntity
import com.rkg.medicinereminder.feature_reminder.data.local.DoseLogDao
import com.rkg.medicinereminder.feature_reminder.data.local.DoseLogEntity

@Database(
    entities = [MedicineEntity::class, DoseLogEntity::class],   // added DoseLogEntity
    version = 3,                                                 // bumped since schema changed
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun doseLogDao(): DoseLogDao   // added

    companion object {
        const val DATABASE_NAME = "medicine_reminder_db"
    }
}