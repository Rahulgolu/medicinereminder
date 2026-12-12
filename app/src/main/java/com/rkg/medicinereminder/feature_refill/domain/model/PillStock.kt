package com.rkg.medicinereminder.feature_refill.domain.model

enum class RefillStatus { OK, LOW, EMPTY }

data class PillStock(
    val medicineId: Long,
    val pillCount: Int,
    val refillThreshold: Int
) {
    val status: RefillStatus
        get() = when {
            pillCount <= 0 -> RefillStatus.EMPTY
            pillCount <= refillThreshold -> RefillStatus.LOW
            else -> RefillStatus.OK
        }

    companion object {
        const val DEFAULT_THRESHOLD = 5

        /** Keep in step with the 9999 cap inside StockDao.addPills. */
        const val MAX_PILLS = 9999
    }
}

/** One pill used: the counts before and after, plus the alert level. */
data class PillChange(val before: Int, val after: Int, val threshold: Int)