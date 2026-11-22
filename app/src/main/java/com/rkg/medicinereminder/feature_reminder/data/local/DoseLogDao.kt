package com.rkg.medicinereminder.feature_reminder.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs ORDER BY scheduledTimeMillis DESC")
    fun getAll(): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId ORDER BY scheduledTimeMillis DESC")
    fun getForMedicine(medicineId: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_logs WHERE id = :id")
    suspend fun getById(id: Long): DoseLogEntity?

    @Query("SELECT * FROM dose_logs WHERE status = 'PENDING'")
    suspend fun getAllPending(): List<DoseLogEntity>

    @Insert
    suspend fun insert(log: DoseLogEntity): Long

    @Query("UPDATE dose_logs SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun getRemindersForMedicineOnce(medicineId: Long): List<DoseLogEntity>

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun deleteForMedicine(medicineId: Long)

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId AND status IN ('PENDING', 'SNOOZED')")
    suspend fun getOpenForMedicine(medicineId: Long): List<DoseLogEntity>

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId AND status IN ('PENDING', 'SNOOZED')")
    suspend fun deleteOpenForMedicine(medicineId: Long)
}