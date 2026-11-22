package com.rkg.medicinereminder.feature_family.domain.repository

import com.rkg.medicinereminder.feature_family.domain.model.*
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import kotlinx.coroutines.flow.Flow

interface FamilyRepository {
    fun observeSession(): Flow<FamilySession?>
    suspend fun register(role: FamilyRole, displayName: String): Result<FamilySession>
    suspend fun createInvite(): Result<InviteCode>
    suspend fun acceptInvite(code: String): Result<FamilyLink>
    suspend fun getLinks(): Result<List<FamilyLink>>
    suspend fun getPatientDoses(patientId: String): Result<List<PatientDose>>
    suspend fun unlink(linkId: String): Result<Unit>
    suspend fun reportDose(reminder: DoseReminder): Result<Unit>
    suspend fun cancelDoses(reminderIds: List<Long>): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
}