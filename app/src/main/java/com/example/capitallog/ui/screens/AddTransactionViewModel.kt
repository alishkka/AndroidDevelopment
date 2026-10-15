package com.example.capitallog.ui.screens

import androidx.lifecycle.ViewModel
import com.example.capitallog.model.Transaction
import com.example.capitallog.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class AddTransactionUiState(
    val type: TransactionType = TransactionType.Expense,
    val amount: String = "",
    val category: String = "Food",
    val date: String = "",
    val note: String = "",
    val amountError: Boolean = false,
    val canSave: Boolean = false,
)

class AddTransactionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState(date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())))
    val uiState = _uiState.asStateFlow()

    private fun change(transform: (AddTransactionUiState) -> AddTransactionUiState) {
        _uiState.update { previous ->
            val next = transform(previous)
            val amount = next.amount.replace(',', '.').toDoubleOrNull()
            val valid = amount != null && amount.isFinite() && amount > 0
            next.copy(amountError = next.amount.isNotBlank() && !valid,
                canSave = valid && next.date.isNotBlank())
        }
    }
    fun onTypeChange(value: TransactionType) = change { it.copy(type = value) }
    fun onAmountChange(value: String) = change { it.copy(amount = value) }
    fun onCategoryChange(value: String) = change { it.copy(category = value) }
    fun onDateChange(value: String) = change { it.copy(date = value) }
    fun onNoteChange(value: String) = change { it.copy(note = value) }

    // Проверка и создание модели выполняются вне composable.
    fun createTransaction(): Transaction? {
        val state = _uiState.value
        if (!state.canSave) return null
        return Transaction("TXN-${UUID.randomUUID()}", state.note.ifBlank { "New transaction" },
            state.category, state.amount.replace(',', '.').toDouble(), state.date, state.note, state.type)
    }
}
