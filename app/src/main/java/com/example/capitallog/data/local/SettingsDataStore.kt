package com.example.capitallog.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// Один экземпляр DataStore на файл — поэтому делегат объявлен на верхнем уровне.
// Миграция переносит тему и язык из старых SharedPreferences("settings"),
// чтобы после обновления приложения выбор пользователя не потерялся.
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "app_settings",
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, "settings")) },
)
