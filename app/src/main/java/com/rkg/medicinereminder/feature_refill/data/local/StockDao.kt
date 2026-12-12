package com.rkg.medicinereminder.feature_refill.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {

    @Query("SELECT * FROM medicine_stock")
    fun observeAll(): Flow<List<StockEntity>>

    @Query("SELECT * FROM medicine_stock WHERE medicineId = :medicineId")
    suspend fun getByMedicineId(medicineId: Long): StockEntity?

    @Upsert
    suspend fun upsert(stock: StockEntity)

    @Query("DELETE FROM medicine_stock WHERE medicineId = :medicineId")
    suspend fun delete(medicineId: Long)

    /** One atomic statement. Returns 1 if a pill was used, 0 if not tracked or already at zero. */
    @Query("UPDATE medicine_stock SET pillCount = pillCount - 1 WHERE medicineId = :medicineId AND pillCount > 0")
    suspend fun consumeOne(medicineId: Long): Int

    /** The 9999 cap must match PillStock.MAX_PILLS. Returns the number of rows changed. */
    @Query("UPDATE medicine_stock SET pillCount = MIN(pillCount + :added, 9999) WHERE medicineId = :medicineId")
    suspend fun addPills(medicineId: Long, added: Int): Int
}