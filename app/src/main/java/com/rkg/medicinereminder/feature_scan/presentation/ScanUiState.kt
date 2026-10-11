package com.rkg.medicinereminder.feature_scan.presentation

data class ScanUiState(
    val isScanning: Boolean = false,
    val errorMessage: String? = null,
    val scanComplete: Boolean = false
)