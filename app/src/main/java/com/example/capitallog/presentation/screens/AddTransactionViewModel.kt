package com.example.capitallog.presentation.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.model.DEFAULT_TRANSACTION_TITLE
import com.example.capitallog.domain.model.balance
import com.example.capitallog.domain.model.balanceAfterSaving
import com.example.capitallog.domain.model.categoriesFor
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import com.example.capitallog.domain.usecase.ObserveTransactionsUseCase
import com.example.capitallog.domain.usecase.isValidDate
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
    // Расход больше, чем есть денег: баланс ушёл бы в минус.
    val insufficientFunds: Boolean = false,
    // Сколько денег доступно для этой операции (показываем в подсказке под суммой).
    val availableBalance: Double = 0.0,
    val dateError: Boolean = false,
    val canSave: Boolean = false,
    // id документа в Firestore, если редактируем существующую операцию.
    val editingId: String? = null,
    val originalTitle: String = "",
)

class AddTransactionViewModel(
    initialType: TransactionType = TransactionType.Expense,
    editingId: String? = null,
    getTransaction: GetTransactionUseCase? = null,
    observeTransactions: ObserveTransactionsUseCase? = null,
) : ViewModel() {
    // Все операции пользователя — нужны, чтобы знать текущий баланс.
    private var allTransactions: List<Transaction> = emptyList()

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            type = initialType,
            category = categoriesFor(initialType).first(),
            date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
        ),
    )
    val uiState = _uiState.asStateFlow()

    init {
        // Следим за операциями из Firestore: баланс всегда актуальный.
        if (observeTransactions != null) {
            viewModelScope.launch {
                try {
                    observeTransactions().collect { items ->
                        allTransactions = items
                        change { it }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("AddTransactionVM", "Could not load balance", e)
                }
            }
        }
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
            // Баланс без редактируемой операции = сколько можно потратить.
            val others = allTransactions.filter { it.id != next.editingId }
            val available = others.balance()
            // Бизнес-правило: после сохранения баланс не должен стать отрицательным.
            val enoughMoney = !valid || amount == null ||
                others.balanceAfterSaving(draft(next, amount)) >= -0.005
            val dateOk = isValidDate(next.date)
            next.copy(
                amountError = next.amount.isNotBlank() && !valid,
                insufficientFunds = !enoughMoney,
                availableBalance = available,
                dateError = next.date.isNotBlank() && !dateOk,
                canSave = valid && enoughMoney && dateOk,
            )
        }
    }

    private fun draft(state: AddTransactionUiState, amount: Double) = Transaction(
        state.editingId.orEmpty(), "", state.category, amount, state.date, state.note, state.type,
    )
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
    // Без заметки сохраняем ключ DEFAULT_TRANSACTION_TITLE — экран переведёт его на язык приложения.
    fun createTransaction(): Transaction? {
        val state = _uiState.value
        if (!state.canSave) return null
        // Новой операции id выдаст Firestore, у редактируемой id уже есть.
        val title = state.note.ifBlank { state.originalTitle.ifBlank { DEFAULT_TRANSACTION_TITLE } }
        return Transaction(state.editingId.orEmpty(), title,
            state.category, state.amount.replace(',', '.').toDouble(), state.date.trim(), state.note, state.type)
    }
}
