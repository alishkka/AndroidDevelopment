package com.example.capitallog

import com.example.capitallog.domain.model.AppSettings
import com.example.capitallog.domain.repository.SettingsRepository
import com.example.capitallog.presentation.localization.AppLanguage
import com.example.capitallog.presentation.settings.SettingsUiState
import com.example.capitallog.presentation.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    // Фейк вместо DataStore.
    private class FakeSettingsRepository : SettingsRepository {
        override val settings = MutableStateFlow(AppSettings())
        override suspend fun setDarkTheme(enabled: Boolean) = settings.update { it.copy(darkTheme = enabled) }
        override suspend fun setLanguage(code: String) = settings.update { it.copy(languageCode = code) }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun themeAndLanguageAreSavedAndShown() = runTest(UnconfinedTestDispatcher()) {
        val vm = SettingsViewModel(FakeSettingsRepository())
        backgroundScope.launch { vm.uiState.collect {} }

        // Тему ещё не выбирали — повторяем системную.
        assertNull((vm.uiState.value as SettingsUiState.Ready).darkTheme)

        vm.onThemeToggle(isCurrentlyDark = false)
        vm.onLanguageChange(AppLanguage.Kazakh)

        val state = vm.uiState.value as SettingsUiState.Ready
        assertEquals(true, state.darkTheme)
        assertEquals(AppLanguage.Kazakh, state.language)
    }
}
