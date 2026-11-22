package com.rkg.medicinereminder.feature_family.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface FamilyApiService {

    // Public: no token needed. Returns 201.
    @POST("api/v1/family/register")
    suspend fun register(@Body body: RegisterRequestDto): RegisterResponseDto

    // Patient only. Returns 201.
    @POST("api/v1/family/invite")
    suspend fun createInvite(): InviteResponseDto

    // Caregiver only. Returns 201.
    @POST("api/v1/family/accept")
    suspend fun acceptInvite(@Body body: AcceptInviteRequestDto): LinkDto

    @GET("api/v1/family/links")
    suspend fun getLinks(): List<LinkDto>

    // Caregiver only. 403 unless an accepted link exists.
    @GET("api/v1/family/dashboard/{patientId}")
    suspend fun getDashboard(@Path("patientId") patientId: String): List<DoseDto>

    // The next four return 200 with an EMPTY body. They are declared as Unit,
    // and Retrofit can fail on a 204 for Unit, so the server answers 200 on purpose.
    @DELETE("api/v1/family/link/{linkId}")
    suspend fun unlink(@Path("linkId") linkId: String)

    // Patient only.
    @POST("api/v1/dose-logs")
    suspend fun reportDose(@Body body: ReportDoseRequestDto)

    // Patient only.
    @POST("api/v1/dose-logs/cancel")
    suspend fun cancelDoses(@Body body: CancelDosesRequestDto)

    @DELETE("api/v1/family/account")
    suspend fun deleteAccount()
}