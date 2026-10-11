package com.rkg.medicinereminder.feature_medicine.data.repository

import com.rkg.medicinereminder.feature_medicine.data.local.MedicineDao
import com.rkg.medicinereminder.feature_medicine.data.local.toDomain
import com.rkg.medicinereminder.feature_medicine.data.local.toEntity
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.feature_medicine.domain.repository.MedicineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MedicineRepositoryImpl @Inject constructor(
    private val dao: MedicineDao
) : MedicineRepository {

    override fun getAllMedicines(): Flow<List<Medicine>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getMedicineById(id: Long): Medicine? =
        dao.getById(id)?.toDomain()

    override suspend fun addMedicine(medicine: Medicine): Long =
        dao.insert(medicine.toEntity())

    override suspend fun updateMedicine(medicine: Medicine) =
        dao.update(medicine.toEntity())

    override suspend fun deleteMedicine(id: Long) =
        dao.deleteById(id)
}