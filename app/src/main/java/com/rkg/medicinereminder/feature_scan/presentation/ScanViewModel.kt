package com.rkg.medicinereminder.feature_scan.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_scan.domain.usecase.ScanPrescriptionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanPrescriptionUseCase: ScanPrescriptionUseCase,
    private val scanResultHolder: ScanResultHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onImageCaptured(imageFile: File) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, errorMessage = null) }

            scanPrescriptionUseCase(imageFile)
                .onSuccess { medicines ->
                    scanResultHolder.set(medicines)
                    _uiState.update { it.copy(isScanning = false, scanComplete = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            errorMessage = e.message ?: "Scan failed. You can enter the medicine manually instead."
                        )
                    }
                }
        }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}