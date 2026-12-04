package com.example.capitallog.presentation.screens

import com.example.capitallog.domain.model.CategoryShare
import com.example.capitallog.domain.model.Transaction

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val allTransactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val categoryShares: List<CategoryShare> = emptyList(),
    val isLoading: Boolean = true,
    // Текст ошибки показывает экран из ресурсов, чтобы он был на языке интерфейса.
    val hasError: Boolean = false,
    // Не удалось сохранить/удалить операцию в Firestore.
    val actionFailed: Boolean = false,
)
