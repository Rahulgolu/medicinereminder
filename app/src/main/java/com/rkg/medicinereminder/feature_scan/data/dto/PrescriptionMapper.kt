package com.rkg.medicinereminder.feature_scan.data.dto

import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import java.time.LocalTime

/**
 * Deliberately defensive: the AI's JSON output is never fully trustworthy
 * (handwriting misreads, missing fields). Every field falls back to a safe
 * default rather than crashing the whole scan if one medicine entry is malformed.
 */
fun PrescriptionResponseDto.toDomain(): List<ExtractedMedicine> =
    medicines.mapNotNull { dto ->
        try {
            ExtractedMedicine(
                name = dto.name?.trim().orEmpty(),
                dosage = dto.dosage?.trim().orEmpty(),
                doseTimes = dto.doseTimes.orEmpty().mapNotNull { timeStr ->
                    try { LocalTime.parse(timeStr) } catch (e: Exception) { null }
                },
                withFood = dto.withFood ?: false
            )
        } catch (e: Exception) {
            null   // skip this one malformed entry rather than failing the whole scan
        }
    }