package com.example.capitallog.presentation.localization

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// Языки приложения. code — это имя папки values-<code> с переводами.
enum class AppLanguage(val code: String, val label: String) {
    English("en", "EN"),
    Russian("ru", "RU"),
    Kazakh("kk", "KK");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: English

        // Первый запуск: язык устройства, если он поддерживается, иначе английский.
        fun default(): AppLanguage = fromCode(Locale.getDefault().language)
    }
}

// Подменяет Context и Configuration для всего содержимого.
// stringResource() берёт строки из выбранного языка и мгновенно обновляет экран.
@Composable
fun ProvideAppLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    val baseContext = LocalContext.current
    // Конфигурацию берём из LocalConfiguration: так Compose узнаёт о её изменениях (поворот и т.п.).
    val baseConfiguration = LocalConfiguration.current
    val localizedContext = remember(language, baseContext, baseConfiguration) {
        val configuration = Configuration(baseConfiguration)
        configuration.setLocale(Locale(language.code))
        baseContext.createConfigurationContext(configuration)
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
    ) {
        content()
    }
}
