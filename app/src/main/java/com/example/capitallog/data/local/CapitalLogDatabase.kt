package com.example.capitallog.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// Локальная база приложения. Экземпляр создаёт Koin (databaseModule) — один на всё приложение.
@Database(entities = [ExchangeRateEntity::class], version = 1, exportSchema = false)
abstract class CapitalLogDatabase : RoomDatabase() {
    abstract fun exchangeRateDao(): ExchangeRateDao

    companion object {
        const val NAME = "capitallog.db"
    }
}
