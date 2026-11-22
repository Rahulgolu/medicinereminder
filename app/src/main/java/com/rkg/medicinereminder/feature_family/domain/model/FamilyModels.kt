package com.rkg.medicinereminder.feature_family.domain.model

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus

enum class FamilyRole { PATIENT, CAREGIVER }
enum class LinkStatus { PENDING, ACCEPTED }

data class FamilySession(
    val userId: String,
    val authToken: String,
    val role: FamilyRole,
    val displayName: String
)

data class InviteCode(val code: String, val expiresAtMillis: Long)

data class PatientDose(
    val id: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTimeMillis: Long,
    val status: DoseStatus
)