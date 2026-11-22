package com.rkg.medicinereminder.feature_family.data.remote

// Requests (we control these, so non-null)
data class RegisterRequestDto(val role: String, val displayName: String)

data class AcceptInviteRequestDto(val inviteCode: String)

data class ReportDoseRequestDto(
    val clientDoseId: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTimeMillis: Long,
    val status: String
)

data class CancelDosesRequestDto(val clientDoseIds: List<Long>)

// Responses: nullable on purpose. Gson bypasses Kotlin null-safety, so a missing
// JSON field would otherwise become a hidden null and crash later.
data class RegisterResponseDto(val userId: String?, val authToken: String?)

data class InviteResponseDto(val inviteCode: String?, val expiresAtMillis: Long?)

data class LinkDto(val linkId: String?, val otherUserId: String?, val otherName: String?, val status: String?)

data class DoseDto(
    val clientDoseId: Long?,
    val medicineName: String?,
    val dosage: String?,
    val scheduledTimeMillis: Long?,
    val status: String?
)

// The server's error body: {"status":404,"error":"Not Found","message":"..."}
data class ServerErrorDto(val message: String?)