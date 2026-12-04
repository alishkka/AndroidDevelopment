package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

// Живой список операций пользователя.
class ObserveTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.observeTransactions()
}
