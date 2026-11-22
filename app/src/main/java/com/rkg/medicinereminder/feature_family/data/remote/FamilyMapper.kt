package com.rkg.medicinereminder.feature_family.data.remote

import com.rkg.medicinereminder.feature_family.domain.model.FamilyLink
import com.rkg.medicinereminder.feature_family.domain.model.LinkStatus
import com.rkg.medicinereminder.feature_family.domain.model.PatientDose
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus

fun LinkDto.toDomain(): FamilyLink? {
    val id = linkId ?: return null
    val other = otherUserId ?: return null
    return FamilyLink(
        linkId = id,
        otherUserId = other,
        otherName = otherName.orEmpty().ifBlank { "Family member" },
        status = if (status == "ACCEPTED") LinkStatus.ACCEPTED else LinkStatus.PENDING
    )
}

fun DoseDto.toDomain(): PatientDose? {
    val id = clientDoseId ?: return null
    val time = scheduledTimeMillis ?: return null
    return PatientDose(
        id = id,
        medicineName = medicineName.orEmpty(),
        dosage = dosage.orEmpty(),
        scheduledTimeMillis = time,
        status = DoseStatus.entries.find { it.name.equals(status, ignoreCase = true) } ?: DoseStatus.PENDING
    )
}