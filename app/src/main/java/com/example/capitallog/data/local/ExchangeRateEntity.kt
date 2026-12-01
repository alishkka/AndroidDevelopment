package com.example.capitallog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.capitallog.domain.model.ExchangeRate

// Data / local
// Одна строка таблицы exchange_rates — курс одной валюты, сохранённый после загрузки из API.
@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey val currency: String,
    val rateInTenge: Double,
    // Порядок валют, как в API-запросе: USD, EUR, RUB...
    val position: Int,
    // Когда курс был загружен (System.currentTimeMillis()).
    val updatedAt: Long,
)

// Entity → доменная модель: UI не видит аннотаций Room.
fun ExchangeRateEntity.toDomain() = ExchangeRate(
    currency = currency,
    rateInTenge = rateInTenge,
    updatedAtMillis = updatedAt,
)
