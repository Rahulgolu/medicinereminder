package com.rkg.medicinereminder.feature_family.domain.repository

import com.google.gson.Gson
import com.rkg.medicinereminder.feature_family.data.local.FamilySessionStore
import com.rkg.medicinereminder.feature_family.data.remote.*
import com.rkg.medicinereminder.feature_family.domain.model.*
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/** Carries the HTTP status (null for network failures) so the repository can react to it. */
private class FamilyApiException(val httpCode: Int?, message: String) : Exception(message)

class FamilyRepositoryImpl @Inject constructor(
    private val api: FamilyApiService,
    private val sessionStore: FamilySessionStore,
    private val gson: Gson
) : FamilyRepository {

    override fun observeSession(): Flow<FamilySession?> = sessionStore.session

    override suspend fun register(role: FamilyRole, displayName: String): Result<FamilySession> = apiCall {
        val res = api.register(RegisterRequestDto(role.name, displayName))
        val session = FamilySession(
            userId = res.userId ?: error("Invalid server response"),
            authToken = res.authToken ?: error("Invalid server response"),
            role = role,
            displayName = displayName
        )
        sessionStore.save(session)
        session
    }

    override suspend fun createInvite(): Result<InviteCode> = apiCall {
        val res = api.createInvite()
        InviteCode(
            code = res.inviteCode ?: error("Invalid server response"),
            expiresAtMillis = res.expiresAtMillis ?: error("Invalid server response")
        )
    }

    override suspend fun acceptInvite(code: String): Result<FamilyLink> = apiCall {
        api.acceptInvite(AcceptInviteRequestDto(code)).toDomain() ?: error("Invalid server response")
    }

    override suspend fun getLinks(): Result<List<FamilyLink>> = apiCall {
        api.getLinks().mapNotNull { it.toDomain() }
    }

    override suspend fun getPatientDoses(patientId: String): Result<List<PatientDose>> = apiCall {
        api.getDashboard(patientId).mapNotNull { it.toDomain() }
    }

    override suspend fun unlink(linkId: String): Result<Unit> = apiCall { api.unlink(linkId) }

    override suspend fun reportDose(reminder: DoseReminder): Result<Unit> {
        // The server has no SKIPPED status yet and would reject it (400), so do not send it for now.
        if (reminder.status == DoseStatus.SKIPPED) return Result.success(Unit)

        // Only patients who opted in report anything. No session = no network call.
        val session = sessionStore.getSession() ?: return Result.success(Unit)
        if (session.role != FamilyRole.PATIENT) return Result.success(Unit)
        return apiCall {
            api.reportDose(
                ReportDoseRequestDto(
                    clientDoseId = reminder.id,
                    medicineName = reminder.medicineName,
                    dosage = reminder.dosage,
                    scheduledTimeMillis = reminder.scheduledTimeMillis,
                    status = reminder.status.name
                )
            )
        }
    }

    override suspend fun cancelDoses(reminderIds: List<Long>): Result<Unit> {
        val session = sessionStore.getSession() ?: return Result.success(Unit)
        if (session.role != FamilyRole.PATIENT) return Result.success(Unit)
        return apiCall { api.cancelDoses(CancelDosesRequestDto(reminderIds)) }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        val result = apiCall { api.deleteAccount() }
        // A 401 means the stored token no longer works (the server was reset, or the token expired).
        // Nothing reachable is left to delete, so the phone must still stop sharing: clear the session.
        val tokenIsDead = (result.exceptionOrNull() as? FamilyApiException)?.httpCode == 401
        return if (result.isSuccess || tokenIsDead) {
            sessionStore.clear()
            Result.success(Unit)
        } else {
            result
        }
    }

    /** Turns network and HTTP failures into readable messages. Never swallows cancellation. */
    private suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(FamilyApiException(e.code(), messageFor(e)))
    } catch (e: IOException) {
        Result.failure(
            FamilyApiException(null, "Can't reach the server. Check your internet connection and try again.")
        )
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun messageFor(e: HttpException): String {
        val code = e.code()
        // These codes carry a clear, user-safe message written by the server.
        val fromServer = when (code) {
            400, 403, 404, 409, 429 -> readServerMessage(e)
            else -> null
        }
        return fromServer ?: when (code) {
            401 -> "Your family session is no longer valid. Delete your family data and sign up again."
            403 -> "You're not allowed to do that."
            404 -> "That code or item was not found, or it has expired."
            409 -> "Already linked."
            429 -> "Too many attempts. Please wait a while and try again."
            in 500..599 -> "The server had a problem. Please try again later."
            else -> "Something went wrong (error $code)."
        }
    }

    private fun readServerMessage(e: HttpException): String? = try {
        e.response()?.errorBody()?.string()
            ?.let { gson.fromJson(it, ServerErrorDto::class.java)?.message }
            ?.takeIf { it.isNotBlank() }
    } catch (ex: Exception) {
        null   // not JSON (for example an HTML error page from a proxy): fall back to the app's own text
    }
}