package com.example.capitallog.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.repository.SettingsRepository
import com.example.capitallog.presentation.localization.AppLanguage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SettingsUiState {
    // DataStore ещё читает файл (доли секунды при запуске).
    data object Loading : SettingsUiState

    data class Ready(
        // null — пользователь ещё не выбирал тему: повторяем системную.
        val darkTheme: Boolean?,
        val language: AppLanguage,
    ) : SettingsUiState
}

// Тема и язык всего приложения. MainActivity только показывает это состояние.
class SettingsViewModel(
    private val repository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = repository.settings
        .map { settings ->
            SettingsUiState.Ready(
                darkTheme = settings.darkTheme,
                language = settings.languageCode?.let(AppLanguage::fromCode) ?: AppLanguage.default(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading,
        )

    // isCurrentlyDark приходит из UI: при первом запуске тема берётся из системы.
    fun onThemeToggle(isCurrentlyDark: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(!isCurrentlyDark) }
    }

    fun onLanguageChange(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language.code) }
    }
}
