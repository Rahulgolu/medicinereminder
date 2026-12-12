package com.rkg.medicinereminder.feature_refill.domain.repository

import com.rkg.medicinereminder.feature_refill.domain.model.PillChange
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeAll(): Flow<Map<Long, PillStock>>
    suspend fun get(medicineId: Long): PillStock?
    suspend fun save(stock: PillStock)
    suspend fun remove(medicineId: Long)

    /** Uses up one pill. Returns null if the medicine is not tracked or is already empty. */
    suspend fun consumeOne(medicineId: Long): PillChange?

    /** Adds pills to the remaining count. Returns the new stock, or null if the medicine is not tracked. */
    suspend fun addPills(medicineId: Long, added: Int): PillStock?
}