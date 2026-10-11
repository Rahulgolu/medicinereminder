package com.rkg.medicinereminder.feature_scan.data.repository

import com.rkg.medicinereminder.core.network.PrescriptionApiService
import com.rkg.medicinereminder.feature_scan.data.dto.toDomain
import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import com.rkg.medicinereminder.feature_scan.domain.repository.PrescriptionRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class PrescriptionRepositoryImpl @Inject constructor(
    private val api: PrescriptionApiService
) : PrescriptionRepository {

    override suspend fun scanPrescription(imageFile: File): Result<List<ExtractedMedicine>> {
        return try {
            val requestBody = imageFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData("image", imageFile.name, requestBody)

            val response = api.scanPrescription(imagePart)
            Result.success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}