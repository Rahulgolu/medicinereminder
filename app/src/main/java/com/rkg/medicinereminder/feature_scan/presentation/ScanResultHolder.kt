package com.rkg.medicinereminder.feature_scan.presentation

import com.rkg.medicinereminder.feature_scan.domain.model.ExtractedMedicine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Navigation Compose can only pass simple types (String, Int) as route arguments —
 * not a List<ExtractedMedicine>. Rather than JSON-encoding the whole list into a
 * URL argument, this @Singleton holder passes it in-memory between ScanViewModel
 * (writer) and ConfirmExtractedMedsViewModel (reader). It's intentionally never
 * persisted to Room — a scan result is transient by design (see feature_scan's
 * folder structure notes: no local/ package here).
 */
@Singleton
class ScanResultHolder @Inject constructor() {
    private val _extractedMedicines = MutableStateFlow<List<ExtractedMedicine>>(emptyList())
    val extractedMedicines: StateFlow<List<ExtractedMedicine>> = _extractedMedicines.asStateFlow()

    fun set(medicines: List<ExtractedMedicine>) {
        _extractedMedicines.value = medicines
    }

    fun clear() {
        _extractedMedicines.value = emptyList()
    }
}