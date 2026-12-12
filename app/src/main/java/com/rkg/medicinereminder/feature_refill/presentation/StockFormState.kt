package com.rkg.medicinereminder.feature_refill.presentation

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock

/** The pill-stock block on the Add/Edit screen. Tracking is off unless the user turns it on. */
data class StockFormState(
    val tracking: Boolean = false,
    val pillCountText: String = "",
    val thresholdText: String = PillStock.DEFAULT_THRESHOLD.toString()
)