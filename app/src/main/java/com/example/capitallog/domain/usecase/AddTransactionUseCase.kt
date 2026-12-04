package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.repository.TransactionRepository

// Проверяет новую операцию и сохраняет её.
class AddTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.addTransaction(transaction.validated())
    }
}
