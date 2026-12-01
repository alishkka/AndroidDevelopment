package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.repository.ExchangeRateRepository

// Загрузить свежие курсы из сети в кэш. Возвращает число сохранённых валют.
class RefreshExchangeRatesUseCase(private val repository: ExchangeRateRepository) {
    suspend operator fun invoke(): Int = repository.refreshRates()
}
