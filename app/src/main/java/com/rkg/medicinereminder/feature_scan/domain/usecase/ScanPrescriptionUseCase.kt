package com.rkg.medicinereminder.feature_scan.domain.usecase

import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import com.rkg.medicinereminder.feature_scan.domain.repository.PrescriptionRepository
import java.io.File
import javax.inject.Inject

class ScanPrescriptionUseCase @Inject constructor(
    private val repository: PrescriptionRepository
) {
    suspend operator fun invoke(imageFile: File): Result<List<ExtractedMedicine>> {
        if (!imageFile.exists() || imageFile.length() == 0L) {
            return Result.failure(IllegalArgumentException("Image file is missing or empty"))
        }
        return repository.scanPrescription(imageFile)
    }
}