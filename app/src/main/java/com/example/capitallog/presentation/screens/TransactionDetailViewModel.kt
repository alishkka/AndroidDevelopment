package com.example.capitallog.presentation.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class TransactionDetailUiState(
    val transaction: Transaction? = null,
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)

// Своя ViewModel у экрана деталей. transactionId приходит из аргумента навигации
// (detail/{transactionId}) через Koin parametersOf.
class TransactionDetailViewModel(
    transactionId: String,
    getTransaction: GetTransactionUseCase,
) : ViewModel() {

    val uiState: StateFlow<TransactionDetailUiState> = getTransaction(transactionId)
        .map { TransactionDetailUiState(transaction = it) }
        .onStart { emit(TransactionDetailUiState(isLoading = true)) }
        .catch { error ->
            Log.e("TransactionDetailVM", "Could not load transaction", error)
            emit(TransactionDetailUiState(hasError = true))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionDetailUiState(isLoading = true),
        )
}
