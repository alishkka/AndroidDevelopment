package com.example.capitallog.domain.model

// Domain
// How many tenge one unit of a currency costs, e.g. USD -> 520.0
data class ExchangeRate(
    val currency: String,
    val rateInTenge: Double,
)
