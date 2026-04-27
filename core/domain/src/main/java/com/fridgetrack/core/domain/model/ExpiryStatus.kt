package com.fridgetrack.core.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ExpiryStatus {
    EXPIRED,
    EXPIRING_SOON,
    FRESH;

    companion object {
        fun from(expiryDate: LocalDate): ExpiryStatus {
            val today = LocalDate.now()
            val daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryDate)
            return when {
                daysUntilExpiry < 0  -> EXPIRED
                daysUntilExpiry <= 3 -> EXPIRING_SOON
                else                 -> FRESH
            }
        }
    }
}