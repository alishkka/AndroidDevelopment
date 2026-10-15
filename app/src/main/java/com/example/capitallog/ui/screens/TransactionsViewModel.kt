package com.example.capitallog.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.data.TransactionRepository
import com.example.capitallog.model.Transaction
import com.example.capitallog.model.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class TransactionsViewModel : ViewModel(){
    private val repository = TransactionRepository()

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    private var allTransactions: List<Transaction> = emptyList()
    private var loadJob: Job? = null

    init {
        Log.d("TransactionsVM", "init: ViewModel создана")

        loadTransactions()
    }

    fun getTransactionById(id: String?): Transaction? {
        return allTransactions.find { it.id == id }
    }

    // Детали тоже наблюдают обновления загрузки и данных.
    fun observeTransaction(id: String?) = uiState.map { state ->
        TransactionDetailUiState(
            transaction = state.allTransactions.find { it.id == id },
            isLoading = state.isLoading,
            error = state.error,
        )
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        updateVisibleTransactions()
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        updateVisibleTransactions()
    }

    fun onRetry() {
        repository.shouldFail = false
        loadTransactions()
    }

    fun onAddTransaction(transaction: Transaction) {
        repository.addTransaction(transaction)
        loadTransactions()
    }

    fun simulateError() {
        repository.shouldFail = true
        loadTransactions()
    }

    private fun loadTransactions() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                allTransactions = repository.getTransactions()
                updateVisibleTransactions()

                _uiState.update {
                    it.copy(isLoading = false)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message
                            ?: "Не удалось загрузить операции."
                    )
                }
            }
        }
    }

    private fun updateVisibleTransactions() {
        _uiState.update { state ->
            val visibleTransactions = allTransactions.filter { transaction ->
                val matchesCategory =
                    state.selectedCategory == "All" ||
                            transaction.category == state.selectedCategory

                val matchesSearch = transaction.title.contains(
                    other = state.searchQuery,
                    ignoreCase = true
                )

                matchesCategory && matchesSearch
            }

            val income = allTransactions
                .filter { it.type == TransactionType.Income }
                .sumOf { it.amount }

            val expenses = allTransactions
                .filter { it.type == TransactionType.Expense }
                .sumOf { it.amount }

            state.copy(
                transactions = visibleTransactions,
                allTransactions = allTransactions,
                income = income,
                expenses = expenses
            )
        }
    }
    override fun onCleared() {
        super.onCleared()
        Log.d("TransactionsVM", "onCleared: ViewModel удалена")
    }
}
