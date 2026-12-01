package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Курсы из кэша. Бизнес-правило: валюты с некорректным курсом (0, NaN) не показываем.
class ObserveExchangeRatesUseCase(private val repository: ExchangeRateRepository) {
    operator fun invoke(): Flow<List<ExchangeRate>> =
        repository.observeRates().map { rates ->
            rates.filter { it.rateInTenge.isFinite() && it.rateInTenge > 0.0 }
        }
}
