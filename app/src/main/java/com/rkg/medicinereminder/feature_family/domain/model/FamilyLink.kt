package com.rkg.medicinereminder.feature_family.domain.model

data class FamilyLink(
    val linkId: String,
    val otherUserId: String,
    val otherName: String,
    val status: LinkStatus
)