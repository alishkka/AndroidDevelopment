package com.example.capitallog.presentation.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.pow

// Тип ошибки; текст берётся из ресурсов на языке интерфейса.
enum class InvestmentError { InvalidInput, OutOfRange }

data class InvestmentUiState(
    val monthlyDeposit: String = "150",
    val annualInterest: String = "6",
    val years: String = "10",
    val result: Double? = null,
    val growth: List<Float> = emptyList(),
    val error: InvestmentError? = null,
)

class InvestmentCalculatorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(InvestmentUiState())
    val uiState = _uiState.asStateFlow()

    init { onCalculate() }

    // Ввод и результат принадлежат ViewModel и переживают поворот.
    fun onMonthlyChange(value: String) = _uiState.update {
        it.copy(monthlyDeposit = value, result = null, growth = emptyList(), error = null)
    }
    fun onInterestChange(value: String) = _uiState.update {
        it.copy(annualInterest = value, result = null, growth = emptyList(), error = null)
    }
    fun onYearsChange(value: String) = _uiState.update {
        it.copy(years = value, result = null, growth = emptyList(), error = null)
    }

    fun onCalculate() {
        val state = _uiState.value
        val monthly = state.monthlyDeposit.replace(',', '.').toDoubleOrNull()
        val interest = state.annualInterest.replace(',', '.').toDoubleOrNull()
        val years = state.years.toIntOrNull()
        if (monthly == null || !monthly.isFinite() || monthly <= 0 ||
            interest == null || !interest.isFinite() || interest !in 0.0..100.0 ||
            years == null || years !in 1..100) {
            _uiState.update { it.copy(error = InvestmentError.InvalidInput) }
            return
        }
        val values = (0..years).map { futureValue(monthly, interest, it) }
        val result = values.last()
        if (!result.isFinite() || result <= 0.0) {
            _uiState.update { it.copy(result = null, growth = emptyList(), error = InvestmentError.OutOfRange) }
            return
        }
        _uiState.update {
            it.copy(result = result, growth = values.map { value -> (value / result).toFloat() }, error = null)
        }
    }

    // Ежемесячная капитализация; взносы в конце каждого месяца.
    private fun futureValue(monthly: Double, interest: Double, years: Int): Double {
        val months = years * 12
        val rate = interest / 100.0 / 12.0
        return if (rate == 0.0) monthly * months
        else monthly * ((1 + rate).pow(months) - 1) / rate
    }
}
