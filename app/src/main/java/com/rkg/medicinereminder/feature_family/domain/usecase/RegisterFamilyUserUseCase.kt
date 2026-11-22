package com.rkg.medicinereminder.feature_family.domain.usecase

import com.rkg.medicinereminder.feature_family.domain.model.FamilyRole
import com.rkg.medicinereminder.feature_family.domain.model.FamilySession
import com.rkg.medicinereminder.feature_family.domain.repository.FamilyRepository
import com.rkg.medicinereminder.feature_reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class RegisterFamilyUserUseCase @Inject constructor(
    private val familyRepository: FamilyRepository,
    private val reminderRepository: ReminderRepository
) {
    suspend operator fun invoke(role: FamilyRole, displayName: String): Result<FamilySession> {
        val name = displayName.trim()
        if (name.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your name"))
        }
        val result = familyRepository.register(role, name)

        if (result.isSuccess && role == FamilyRole.PATIENT) {
            // Upload doses scheduled before sharing started. Only FUTURE ones: old,
            // never-answered doses would otherwise appear as instant false "missed" alerts.
            val now = System.currentTimeMillis()
            reminderRepository.getAllPendingReminders()
                .filter { it.scheduledTimeMillis > now }
                .forEach { familyRepository.reportDose(it) }
        }
        return result
    }
}