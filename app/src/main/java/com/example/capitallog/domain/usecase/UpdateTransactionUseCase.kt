package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.repository.TransactionRepository

// Проверяет изменённую операцию и сохраняет её под тем же id.
class UpdateTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) {
        if (transaction.id.isBlank()) throw InvalidTransactionException("Missing transaction id")
        repository.updateTransaction(transaction.validated())
    }
}
