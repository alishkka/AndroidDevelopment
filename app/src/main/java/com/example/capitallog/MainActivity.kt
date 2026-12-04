package com.example.capitallog

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.presentation.localization.ProvideAppLanguage
import com.example.capitallog.presentation.navigation.FinTrackerApp
import com.example.capitallog.presentation.settings.SettingsUiState
import com.example.capitallog.presentation.settings.SettingsViewModel
import com.example.capitallog.presentation.theme.CapitalLogTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    // Активность создана: настраиваем окно и интерфейс.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate")

        setContent {
            // Тема и язык хранятся в DataStore; Activity только показывает их.
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
            // Пока DataStore читает файл, видна заставка окна — без мигания чужой темы.
            val ready = settings as? SettingsUiState.Ready ?: return@setContent

            val isDark = ready.darkTheme ?: isSystemInDarkTheme()

            // Значки системных панелей должны контрастировать с выбранной темой.
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = systemBarStyle(isDark),
                    navigationBarStyle = systemBarStyle(isDark),
                )
                onDispose {}
            }

            CompositionLocalProvider(LocalActivityResultRegistryOwner provides this@MainActivity) {
                ProvideAppLanguage(ready.language) {
                    CapitalLogTheme(darkTheme = isDark) {
                        FinTrackerApp(
                            isDarkTheme = isDark,
                            onThemeToggle = { settingsViewModel.onThemeToggle(isCurrentlyDark = isDark) },
                            language = ready.language,
                            onLanguageChange = settingsViewModel::onLanguageChange,
                        )
                    }
                }
            }
        }
    }

    private fun systemBarStyle(isDark: Boolean): SystemBarStyle =
        if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }

    override fun onStart() {
        super.onStart()
        Log.d("MainActivity", "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("MainActivity", "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("MainActivity", "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("MainActivity", "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("MainActivity", "onDestroy")
    }
}
