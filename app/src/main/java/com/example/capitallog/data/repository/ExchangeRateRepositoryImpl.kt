package com.example.capitallog.data.repository

import com.example.capitallog.data.remote.ExchangeRateApi
import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.domain.repository.ExchangeRateRepository

// SIS6 Step 2: the API comes in through the constructor (asked for, not built).
// Koin will pass it in (Step 3).
class ExchangeRateRepositoryImpl(
    private val api: ExchangeRateApi
) : ExchangeRateRepository {

    override suspend fun getRates(): List<ExchangeRate> {
        val dto = api.getLatestRates(base = "USD")
        val rates = dto.rates
        if (dto.result != "success" || rates == null) {
            throw IllegalStateException("Could not load exchange rates")
        }

        // API gives "1 USD = X currency". We want "1 currency = X tenge".
        val tengePerUsd = rates.getValue("KZT")

        // DTO -> domain model
        return CURRENCIES.mapNotNull { code ->
            val perUsd = rates[code] ?: return@mapNotNull null
            ExchangeRate(currency = code, rateInTenge = tengePerUsd / perUsd)
        }
    }

    private companion object {
        val CURRENCIES = listOf("USD", "EUR", "RUB", "CNY", "GBP", "TRY", "AED", "KGS", "UZS")
    }
}
