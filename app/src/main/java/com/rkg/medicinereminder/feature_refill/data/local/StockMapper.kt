package com.rkg.medicinereminder.feature_refill.data.local

import com.rkg.medicinereminder.feature_refill.domain.model.PillStock

fun StockEntity.toDomain(): PillStock = PillStock(medicineId, pillCount, refillThreshold)

fun PillStock.toEntity(): StockEntity = StockEntity(medicineId, pillCount, refillThreshold)