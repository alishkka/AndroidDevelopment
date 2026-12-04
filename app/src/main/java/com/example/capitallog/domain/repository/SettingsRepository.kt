package com.example.capitallog.domain.repository

import com.example.capitallog.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

// Domain knows only that settings can be read and saved, not that DataStore stores them.
interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setDarkTheme(enabled: Boolean)

    suspend fun setLanguage(code: String)
}
