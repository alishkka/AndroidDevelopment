package com.example.capitallog.domain.model

// Domain
// How many tenge one unit of a currency costs, e.g. USD -> 520.0
data class ExchangeRate(
    val currency: String,
    val rateInTenge: Double,
    // When the rate was downloaded; shown as "Updated at" when the app is offline.
    val updatedAtMillis: Long,
)
