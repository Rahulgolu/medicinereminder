package com.rkg.medicinereminder.feature_medicine.domain.repository


import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import kotlinx.coroutines.flow.Flow

interface MedicineRepository {
    fun getAllMedicines(): Flow<List<Medicine>>
    suspend fun getMedicineById(id: Long): Medicine?
    suspend fun addMedicine(medicine: Medicine): Long
    suspend fun updateMedicine(medicine: Medicine)
    suspend fun deleteMedicine(id: Long)
}