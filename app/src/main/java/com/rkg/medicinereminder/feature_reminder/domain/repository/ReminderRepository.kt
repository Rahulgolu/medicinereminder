package com.rkg.medicinereminder.feature_reminder.domain.repository

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getAllReminders(): Flow<List<DoseReminder>>
    fun getRemindersForMedicine(medicineId: Long): Flow<List<DoseReminder>>
    suspend fun getReminderById(id: Long): DoseReminder?
    suspend fun addReminder(reminder: DoseReminder): Long
    suspend fun updateReminderStatus(id: Long, status: com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus)
    suspend fun deleteRemindersForMedicine(medicineId: Long)
    suspend fun getAllPendingReminders(): List<DoseReminder>   // used by BootReceiver to reschedule
}