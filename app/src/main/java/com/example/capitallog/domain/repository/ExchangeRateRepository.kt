package com.example.capitallog.domain.repository

import com.example.capitallog.domain.model.ExchangeRate

// SIS6 Step 2: the repository has an interface.
// Domain knows WHAT it can get, not HOW (no Retrofit, no Android here).
interface ExchangeRateRepository {
    suspend fun getRates(): List<ExchangeRate>
}
