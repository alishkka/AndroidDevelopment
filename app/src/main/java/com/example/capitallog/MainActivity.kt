package com.example.capitallog

import android.content.Context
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.capitallog.presentation.localization.AppLanguage
import com.example.capitallog.presentation.localization.ProvideAppLanguage
import com.example.capitallog.presentation.navigation.FinTrackerApp
import com.example.capitallog.presentation.theme.CapitalLogTheme

class MainActivity : ComponentActivity() {

    // Активность создана: настраиваем окно и интерфейс.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate")

        val preferences = getSharedPreferences("settings", Context.MODE_PRIVATE)

        setContent {
            // Выбранный язык переживает поворот экрана и перезапуск приложения.
            var languageCode by rememberSaveable {
                mutableStateOf(
                    preferences.getString("language", null) ?: AppLanguage.default().code,
                )
            }
            val language = AppLanguage.fromCode(languageCode)

            // Тема: первый запуск повторяет системную, дальше выбор сохраняется.
            val systemDark = isSystemInDarkTheme()
            var isDark by rememberSaveable {
                mutableStateOf(
                    if (preferences.contains("dark_theme")) {
                        preferences.getBoolean("dark_theme", true)
                    } else {
                        systemDark
                    },
                )
            }

            // Значки системных панелей должны контрастировать с выбранной темой.
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            CompositionLocalProvider(LocalActivityResultRegistryOwner provides this@MainActivity) {
                ProvideAppLanguage(language) {
                    CapitalLogTheme(darkTheme = isDark) {
                        FinTrackerApp(
                            isDarkTheme = isDark,
                            onThemeToggle = {
                                isDark = !isDark
                                preferences.edit().putBoolean("dark_theme", isDark).apply()
                            },
                            language = language,
                            onLanguageChange = { selected ->
                                languageCode = selected.code
                                preferences.edit().putString("language", selected.code).apply()
                            },
                        )
                    }
                }
            }
        }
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
