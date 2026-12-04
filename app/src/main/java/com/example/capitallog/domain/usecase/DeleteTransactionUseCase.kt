package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.repository.TransactionRepository

class DeleteTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: String) {
        if (id.isBlank()) throw InvalidTransactionException("Missing transaction id")
        repository.deleteTransaction(id)
    }
}
