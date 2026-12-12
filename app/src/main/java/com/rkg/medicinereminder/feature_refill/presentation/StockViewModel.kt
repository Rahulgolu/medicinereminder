package com.rkg.medicinereminder.feature_refill.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.usecase.AddPillsUseCase
import com.rkg.medicinereminder.feature_refill.domain.usecase.ObserveStockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    observeStock: ObserveStockUseCase,
    private val addPills: AddPillsUseCase
) : ViewModel() {

    val stock: StateFlow<Map<Long, PillStock>> = observeStock()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun onAddPills(medicineId: Long, added: Int) {
        viewModelScope.launch {
            addPills(medicineId, added).onFailure { Log.w("Stock", "Could not add pills: ${it.message}") }
        }
    }
}