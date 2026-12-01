package com.example.capitallog.presentation.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.repository.TransactionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Три состояния загрузки списка из Firestore.
sealed interface LoadState {
    data object Loading : LoadState
    data class Success(val items: List<Transaction>) : LoadState
    data object Error : LoadState
}

private data class Filters(
    val searchQuery: String = "",
    val selectedCategory: String = "All",
)

//Presentation
@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(
    private val repository: TransactionRepository,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val filters = MutableStateFlow(Filters())
    // Увеличиваем число — flatMapLatest заново подписывается на Firestore (кнопка Retry).
    private val retryTrigger = MutableStateFlow(0)
    // Ошибка сохранения/удаления (например, нет прав по правилам безопасности).
    private val actionFailed = MutableStateFlow(false)

    // SIS7 Step 4: живой поток из snapshots() → Loading / Success / Error.
    private val loadState: Flow<LoadState> = retryTrigger.flatMapLatest {
        repository.observeTransactions()
            .map<List<Transaction>, LoadState> { LoadState.Success(it) }
            .onStart { emit(LoadState.Loading) }
            // Ошибка в потоке не роняет приложение — показываем её на экране.
            .catch { error ->
                Log.e("TransactionsVM", "Firestore listener failed", error)
                emit(LoadState.Error)
            }
    }

    // stateIn превращает поток в StateFlow. WhileSubscribed(5_000): слушатель Firestore
    // живёт, пока экран на виду, и ещё 5 секунд (переживает поворот экрана).
    val uiState: StateFlow<TransactionsUiState> =
        combine(loadState, filters, actionFailed, ::buildState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TransactionsUiState(),
            )

    fun observeTransaction(id: String?) = uiState.map { state ->
        TransactionDetailUiState(
            transaction = state.allTransactions.find { it.id == id },
            isLoading = state.isLoading,
            hasError = state.hasError,
        )
    }

    fun onSearchChange(query: String) = filters.update { it.copy(searchQuery = query) }

    fun onCategorySelected(category: String) = filters.update { it.copy(selectedCategory = category) }

    fun onRetry() {
        actionFailed.value = false
        retryTrigger.update { it + 1 }
    }

    // Список обновлять не нужно: Firestore сам пришлёт новый снимок.
    fun onAddTransaction(transaction: Transaction) = runAction {
        repository.addTransaction(transaction)
        analytics.logTransactionAdded(transaction.type)
    }

    fun onUpdateTransaction(transaction: Transaction) = runAction {
        repository.updateTransaction(transaction)
        analytics.logTransactionUpdated(transaction.type)
    }

    fun onDeleteTransaction(transaction: Transaction) = runAction {
        repository.deleteTransaction(transaction.id)
        analytics.logTransactionDeleted(transaction.type)
    }

    fun onDismissActionError() {
        actionFailed.value = false
    }

    private fun runAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            actionFailed.value = false
            try {
                action()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("TransactionsVM", "Firestore write failed", exception)
                actionFailed.value = true
            }
        }
    }

    private fun buildState(load: LoadState, filters: Filters, failed: Boolean): TransactionsUiState {
        val all = (load as? LoadState.Success)?.items.orEmpty()

        val visible = all.filter { transaction ->
            val matchesCategory = filters.selectedCategory == "All" ||
                transaction.category == filters.selectedCategory
            val matchesSearch = transaction.title.contains(filters.searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }

        val income = all.filter { it.type == TransactionType.Income }.sumOf { it.amount }
        val expenseList = all.filter { it.type == TransactionType.Expense }
        val expenses = expenseList.sumOf { it.amount }

        // Отчёт: пять самых «дорогих» категорий и их доля в расходах.
        val shares = if (expenses > 0.0) {
            expenseList
                .groupBy { it.category }
                .map { (category, items) -> category to items.sumOf { it.amount } }
                .sortedByDescending { it.second }
                .take(5)
                .map { (category, sum) -> CategoryShare(category, (sum / expenses).toFloat()) }
        } else {
            emptyList()
        }

        return TransactionsUiState(
            transactions = visible,
            allTransactions = all,
            searchQuery = filters.searchQuery,
            selectedCategory = filters.selectedCategory,
            income = income,
            expenses = expenses,
            categoryShares = shares,
            isLoading = load is LoadState.Loading,
            hasError = load is LoadState.Error,
            actionFailed = failed,
        )
    }
}
