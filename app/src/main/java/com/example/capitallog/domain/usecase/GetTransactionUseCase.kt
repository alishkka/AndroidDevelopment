package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Одна операция по id. null — операции нет (удалена или id неверный).
class GetTransactionUseCase(private val repository: TransactionRepository) {
    operator fun invoke(id: String): Flow<Transaction?> =
        repository.observeTransactions().map { list -> list.find { it.id == id } }
}
