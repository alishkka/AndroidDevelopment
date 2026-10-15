package com.example.capitallog.ui.screens

import com.example.capitallog.model.Transaction


data class TransactionsUiState (
    val transactions: List<Transaction> = emptyList(),
    val allTransactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val isLoading: Boolean = true,
    val error: String? = null,
)
