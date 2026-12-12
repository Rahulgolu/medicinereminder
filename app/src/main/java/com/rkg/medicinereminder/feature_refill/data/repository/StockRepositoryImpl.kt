package com.rkg.medicinereminder.feature_refill.data.repository

import com.rkg.medicinereminder.feature_refill.data.local.StockDao
import com.rkg.medicinereminder.feature_refill.data.local.toDomain
import com.rkg.medicinereminder.feature_refill.data.local.toEntity
import com.rkg.medicinereminder.feature_refill.domain.model.PillChange
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val dao: StockDao
) : StockRepository {

    override fun observeAll(): Flow<Map<Long, PillStock>> =
        dao.observeAll().map { rows -> rows.associate { it.medicineId to it.toDomain() } }

    override suspend fun get(medicineId: Long): PillStock? =
        dao.getByMedicineId(medicineId)?.toDomain()

    override suspend fun save(stock: PillStock) {
        dao.upsert(stock.toEntity())
    }

    override suspend fun remove(medicineId: Long) {
        dao.delete(medicineId)
    }

    override suspend fun consumeOne(medicineId: Long): PillChange? {
        if (dao.consumeOne(medicineId) == 0) return null
        val now = dao.getByMedicineId(medicineId) ?: return null
        return PillChange(before = now.pillCount + 1, after = now.pillCount, threshold = now.refillThreshold)
    }

    override suspend fun addPills(medicineId: Long, added: Int): PillStock? {
        if (dao.addPills(medicineId, added) == 0) return null
        return dao.getByMedicineId(medicineId)?.toDomain()
    }
}