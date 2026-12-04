package com.example.capitallog.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.notification.ReminderNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Тип ошибки; текст берётся из ресурсов на языке интерфейса.
enum class ReminderError { InvalidMinutes, PermissionDenied, NotificationFailed }

data class ReminderUiState(
    val minutes: String = "1",
    val secondsLeft: Int = 0,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val error: ReminderError? = null,
)

// Таймер напоминания о взносе. Вся логика и состояние живут здесь,
// поэтому отсчёт переживает поворот экрана.
class InvestmentReminderViewModel(
    private val notifier: ReminderNotifier,
    private val tickMillis: Long = 1_000L,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState = _uiState.asStateFlow()

    // Ссылка на корутину таймера, чтобы её можно было отменить.
    private var timerJob: Job? = null

    fun onMinutesChange(value: String) = _uiState.update {
        it.copy(minutes = value, error = null, isFinished = false)
    }

    // title/text приходят из UI, чтобы уведомление было на выбранном языке.
    fun onStart(title: String, text: String) {
        val minutes = _uiState.value.minutes.replace(',', '.').toDoubleOrNull()
        val seconds = minutes?.takeIf { it.isFinite() && it > 0 && it <= MAX_MINUTES }
            ?.let { (it * 60).roundToInt() }
        if (seconds == null || seconds < 1) {
            _uiState.update { it.copy(error = ReminderError.InvalidMinutes) }
            return
        }

        timerJob?.cancel()
        _uiState.update {
            it.copy(secondsLeft = seconds, isRunning = true, isFinished = false, error = null)
        }

        // viewModelScope отменит корутину сам, когда ViewModel уничтожится.
        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0) {
                delay(tickMillis)
                _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
            }
            _uiState.update { it.copy(isRunning = false, isFinished = true) }
            showNotification(title, text)
        }
    }

    fun onStop() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isRunning = false, secondsLeft = 0, isFinished = false) }
    }

    // Пользователь отказал в разрешении в системном диалоге.
    fun onPermissionDenied() = _uiState.update {
        it.copy(error = ReminderError.PermissionDenied)
    }

    private fun showNotification(title: String, text: String) {
        try {
            notifier.show(title, text)
        } catch (e: SecurityException) {
            // Разрешение отозвали, пока шёл таймер.
            _uiState.update { it.copy(error = ReminderError.PermissionDenied) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = ReminderError.NotificationFailed) }
        }
    }

    private companion object {
        const val MAX_MINUTES = 24 * 60.0
    }
}
