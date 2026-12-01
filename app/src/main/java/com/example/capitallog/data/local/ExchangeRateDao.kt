package com.example.capitallog.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchangeRateDao {

    // Flow: Room сам присылает новый список после каждой записи в таблицу.
    @Query("SELECT * FROM exchange_rates ORDER BY position")
    fun observeAll(): Flow<List<ExchangeRateEntity>>

    @Upsert
    suspend fun upsertAll(rates: List<ExchangeRateEntity>)

    @Query("DELETE FROM exchange_rates")
    suspend fun deleteAll()

    // Старые курсы заменяем новыми одной транзакцией: экран не увидит пустую таблицу.
    @Transaction
    suspend fun replaceAll(rates: List<ExchangeRateEntity>) {
        deleteAll()
        upsertAll(rates)
    }
}
