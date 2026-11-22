package com.rkg.medicinereminder.feature_reminder.domain.repository

import com.rkg.medicinereminder.core.alarm.AlarmScheduler
import com.rkg.medicinereminder.feature_reminder.data.local.DoseLogDao
import com.rkg.medicinereminder.feature_reminder.data.local.toDomain
import com.rkg.medicinereminder.feature_reminder.data.local.toEntity
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val dao: DoseLogDao,
    private val alarmScheduler: AlarmScheduler
) : ReminderRepository {

    override fun getAllReminders(): Flow<List<DoseReminder>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getRemindersForMedicine(medicineId: Long): Flow<List<DoseReminder>> =
        dao.getForMedicine(medicineId).map { list -> list.map { it.toDomain() } }

    override suspend fun getReminderById(id: Long): DoseReminder? =
        dao.getById(id)?.toDomain()

    override suspend fun addReminder(reminder: DoseReminder): Long =
        dao.insert(reminder.toEntity())

    override suspend fun updateReminderStatus(id: Long, status: DoseStatus) =
        dao.updateStatus(id, status.name)

    /**
     * Removes only doses still waiting for an answer, and cancels their alarms. TAKEN, SKIPPED and
     * MISSED rows are history and stay. (Deleting the medicine itself still removes its history,
     * because of the database's foreign key.)
     */
    override suspend fun deleteRemindersForMedicine(medicineId: Long) {
        dao.getOpenForMedicine(medicineId).forEach {
            alarmScheduler.cancel(it.toDomain()) }
        dao.deleteOpenForMedicine(medicineId)
    }

    override suspend fun getAllPendingReminders(): List<DoseReminder> =
        dao.getAllPending().map { it.toDomain() }
}