package com.example.capitallog.di

import androidx.room.Room
import com.example.capitallog.data.local.CapitalLogDatabase
import com.example.capitallog.data.local.settingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// Всё локальное хранение: база Room и DataStore.
val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), CapitalLogDatabase::class.java, CapitalLogDatabase.NAME)
            .build()
    }
    single { get<CapitalLogDatabase>().exchangeRateDao() }
    // DataStore с настройками пользователя.
    single { androidContext().settingsDataStore }
}
