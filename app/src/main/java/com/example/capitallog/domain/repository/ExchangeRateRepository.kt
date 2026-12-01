package com.example.capitallog.domain.repository

import com.example.capitallog.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow

// Domain knows WHAT it can get, not HOW (no Retrofit, Room or Android here).
// Offline-first: the screen always reads the local cache, the network only refreshes it.
interface ExchangeRateRepository {
    // Cached rates; a new list arrives after every successful refresh.
    fun observeRates(): Flow<List<ExchangeRate>>

    // Downloads fresh rates and saves them to the cache. Returns how many were saved.
    // Throws if there is no network or the API answers with an error.
    suspend fun refreshRates(): Int
}
