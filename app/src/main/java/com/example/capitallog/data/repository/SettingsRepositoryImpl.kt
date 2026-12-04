package com.example.capitallog.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.capitallog.domain.model.AppSettings
import com.example.capitallog.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// DataStore приходит из Koin (databaseModule). Чтение и запись DataStore сам
// выполняет в фоне, поэтому здесь не нужен withContext(Dispatchers.IO).
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        // Файл повреждён или не читается — работаем с настройками по умолчанию.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            AppSettings(
                darkTheme = prefs[DARK_THEME],
                languageCode = prefs[LANGUAGE],
            )
        }

    override suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[DARK_THEME] = enabled }
    }

    override suspend fun setLanguage(code: String) {
        dataStore.edit { it[LANGUAGE] = code }
    }

    private companion object {
        // Те же имена ключей, что были в SharedPreferences, — миграция переносит их как есть.
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")
    }
}
