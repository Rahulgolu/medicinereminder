package com.rkg.medicinereminder.feature_scan.domain.repository

import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import java.io.File

interface PrescriptionRepository {
    suspend fun scanPrescription(imageFile: File): Result<List<ExtractedMedicine>>
}