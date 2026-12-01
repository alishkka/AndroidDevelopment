package com.example.capitallog.data.repository

import com.example.capitallog.data.local.ExchangeRateDao
import com.example.capitallog.data.local.ExchangeRateEntity
import com.example.capitallog.data.local.toDomain
import com.example.capitallog.data.remote.ExchangeRateApi
import com.example.capitallog.data.remote.ExchangeRatesDto
import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

// API (Retrofit) и DAO (Room) приходят из Koin через конструктор.
// Схема кэша: экран читает только Room, сеть лишь обновляет Room.
// Поэтому без интернета экран показывает последние сохранённые курсы.
class ExchangeRateRepositoryImpl(
    private val api: ExchangeRateApi,
    private val dao: ExchangeRateDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis,
) : ExchangeRateRepository {

    override fun observeRates(): Flow<List<ExchangeRate>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    // Сеть и база — I/O, поэтому работаем на Dispatchers.IO.
    override suspend fun refreshRates(): Int = withContext(ioDispatcher) {
        val entities = api.getLatestRates(base = "USD").toEntities(clock())
        dao.replaceAll(entities)
        entities.size
    }

    // DTO → entity. API даёт «1 USD = X валюты», нам нужно «1 валюта = X тенге».
    private fun ExchangeRatesDto.toEntities(now: Long): List<ExchangeRateEntity> {
        val allRates = rates
        val tengePerUsd = allRates?.get("KZT")
        if (result != "success" || allRates == null || tengePerUsd == null) {
            throw IOException("Could not load exchange rates")
        }
        return CURRENCIES.mapNotNull { code -> allRates[code]?.let { code to it } }
            .mapIndexed { index, (code, perUsd) ->
                ExchangeRateEntity(
                    currency = code,
                    rateInTenge = tengePerUsd / perUsd,
                    position = index,
                    updatedAt = now,
                )
            }
    }

    private companion object {
        val CURRENCIES = listOf("USD", "EUR", "RUB", "CNY", "GBP", "TRY", "AED", "KGS", "UZS")
    }
}
