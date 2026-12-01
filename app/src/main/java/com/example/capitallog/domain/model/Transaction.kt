package com.example.capitallog.domain.model

enum class TransactionType { Income, Expense }

// Domain
// One immutable model describes every item shown in the transaction list.
data class Transaction(
    val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val note: String,
    val type: TransactionType,
)
