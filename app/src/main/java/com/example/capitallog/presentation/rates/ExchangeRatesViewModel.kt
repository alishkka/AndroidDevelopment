package com.example.capitallog.presentation.rates

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.domain.usecase.ObserveExchangeRatesUseCase
import com.example.capitallog.domain.usecase.RefreshExchangeRatesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Ровно одно состояние экрана в каждый момент времени.
sealed interface ExchangeRatesUiState {
    data object Loading : ExchangeRatesUiState
    data object Empty : ExchangeRatesUiState
    // Кэш пуст и сеть недоступна — показываем ошибку и кнопку Retry.
    data object Error : ExchangeRatesUiState
    data class Content(
        val rates: List<ExchangeRate>,
        val updatedAtMillis: Long,
        // Идёт обновление поверх уже показанных курсов.
        val isRefreshing: Boolean,
        // Обновить не удалось: курсы взяты из кэша Room.
        val isOffline: Boolean,
    ) : ExchangeRatesUiState
}

// Чем закончилась последняя попытка загрузки из сети.
private sealed interface RefreshStatus {
    data object InProgress : RefreshStatus
    data class Done(val savedCount: Int) : RefreshStatus
    data object Failed : RefreshStatus
}

class ExchangeRatesViewModel(
    observeRates: ObserveExchangeRatesUseCase,
    private val refreshRates: RefreshExchangeRatesUseCase,
) : ViewModel() {

    private val refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.InProgress)

    // Room (Flow) + статус сети → одно состояние экрана. stateIn делает из этого StateFlow.
    val uiState: StateFlow<ExchangeRatesUiState> =
        combine(
            observeRates().catch { error ->
                Log.e(TAG, "Could not read cached rates", error)
                emit(emptyList())
            },
            refreshStatus,
            ::toUiState,
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExchangeRatesUiState.Loading,
        )

    init {
        refresh()
    }

    fun onRetry() = refresh()

    private fun refresh() {
        viewModelScope.launch {
            refreshStatus.value = RefreshStatus.InProgress
            refreshStatus.value = try {
                RefreshStatus.Done(refreshRates())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Нет сети или API ответил ошибкой — остаёмся на кэше.
                Log.w(TAG, "Could not refresh rates", e)
                RefreshStatus.Failed
            }
        }
    }

    private fun toUiState(rates: List<ExchangeRate>, status: RefreshStatus): ExchangeRatesUiState {
        if (rates.isNotEmpty()) {
            return ExchangeRatesUiState.Content(
                rates = rates,
                updatedAtMillis = rates.maxOf { it.updatedAtMillis },
                isRefreshing = status == RefreshStatus.InProgress,
                isOffline = status == RefreshStatus.Failed,
            )
        }
        return when (status) {
            RefreshStatus.InProgress -> ExchangeRatesUiState.Loading
            RefreshStatus.Failed -> ExchangeRatesUiState.Error
            // Сохранили курсы, но Room ещё не прислал их — ждём, а не мигаем пустым экраном.
            is RefreshStatus.Done ->
                if (status.savedCount > 0) ExchangeRatesUiState.Loading else ExchangeRatesUiState.Empty
        }
    }

    private companion object {
        const val TAG = "ExchangeRatesVM"
    }
}
