package com.example.capitallog.presentation.screens

import androidx.lifecycle.ViewModel
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddTransactionUiState(
    val type: TransactionType = TransactionType.Expense,
    val amount: String = "",
    val category: String = "Food",
    val date: String = "",
    val note: String = "",
    val amountError: Boolean = false,
    val canSave: Boolean = false,
    // id документа в Firestore, если редактируем существующую операцию.
    val editingId: String? = null,
    val originalTitle: String = "",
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

    // Заполняем форму данными операции, которую редактируем.
    fun startEditing(transaction: Transaction) = change {
        it.copy(
            editingId = transaction.id,
            originalTitle = transaction.title,
            type = transaction.type,
            amount = transaction.amount.toString(),
            category = transaction.category,
            date = transaction.date,
            note = transaction.note,
        )
    }

    // Проверка и создание модели выполняются вне composable.
    fun createTransaction(defaultTitle: String = "New transaction"): Transaction? {
        val state = _uiState.value
        if (!state.canSave) return null
        // Новой операции id выдаст Firestore, у редактируемой id уже есть.
        val title = state.note.ifBlank { state.originalTitle.ifBlank { defaultTitle } }
        return Transaction(state.editingId.orEmpty(), title,
            state.category, state.amount.replace(',', '.').toDouble(), state.date, state.note, state.type)
    }
}
