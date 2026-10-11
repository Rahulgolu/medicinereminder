package com.rkg.medicinereminder.core.network

import com.rkg.medicinereminder.feature_scan.data.dto.PrescriptionResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface PrescriptionApiService {
    @Multipart
    @POST("api/v1/prescriptions/scan")
    suspend fun scanPrescription(@Part image: MultipartBody.Part): PrescriptionResponseDto
}