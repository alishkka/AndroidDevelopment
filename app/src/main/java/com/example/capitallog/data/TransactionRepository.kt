package com.example.capitallog.data

import com.example.capitallog.model.Transaction
import kotlinx.coroutines.delay

class TransactionRepository {

    private var transactions: List<Transaction> =
        sampleTransactions.toList()

    // Включаем для проверки экрана ошибки.
    var shouldFail: Boolean = false

    suspend fun getTransactions(): List<Transaction> {
        delay(1_000)

        if (shouldFail) {
            throw IllegalStateException(
                "Не удалось загрузить операции. Попробуйте ещё раз."
            )
        }

        return transactions.toList()
    }

    fun addTransaction(transaction: Transaction) {
        transactions = listOf(transaction) + transactions
    }
}