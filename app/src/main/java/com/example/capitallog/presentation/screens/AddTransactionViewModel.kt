package com.example.capitallog.presentation.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.model.categoriesFor
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

class AddTransactionViewModel(
    initialType: TransactionType = TransactionType.Expense,
    editingId: String? = null,
    getTransaction: GetTransactionUseCase? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            type = initialType,
            category = categoriesFor(initialType).first(),
            date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
        ),
    )
    val uiState = _uiState.asStateFlow()

    init {
        // Режим редактирования: ждём операцию из Firestore и один раз заполняем форму.
        if (editingId != null && getTransaction != null) {
            viewModelScope.launch {
                try {
                    getTransaction(editingId).filterNotNull().first().let(::startEditing)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("AddTransactionVM", "Could not load transaction for editing", e)
                }
            }
        }
    }

    private fun change(transform: (AddTransactionUiState) -> AddTransactionUiState) {
        _uiState.update { previous ->
            val next = transform(previous)
            val amount = next.amount.replace(',', '.').toDoubleOrNull()
            val valid = amount != null && amount.isFinite() && amount > 0
            next.copy(amountError = next.amount.isNotBlank() && !valid,
                canSave = valid && next.date.isNotBlank())
        }
    }
    // Сменили тип — если старая категория к нему не подходит, берём первую подходящую.
    fun onTypeChange(value: TransactionType) = change { state ->
        val allowed = categoriesFor(value)
        state.copy(
            type = value,
            category = state.category.takeIf { it in allowed } ?: allowed.first(),
        )
    }
    fun onAmountChange(value: String) = change { it.copy(amount = value) }
    fun onCategoryChange(value: String) = change { it.copy(category = value) }
    fun onDateChange(value: String) = change { it.copy(date = value) }
    fun onNoteChange(value: String) = change { it.copy(note = value) }

    // Заполняем форму данными операции, которую редактируем.
    private fun startEditing(transaction: Transaction) = change {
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
