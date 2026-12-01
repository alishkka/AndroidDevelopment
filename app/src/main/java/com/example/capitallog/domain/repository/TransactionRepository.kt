package com.example.capitallog.domain.repository

import com.example.capitallog.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

// SIS7 Step 4: данные пользователя живут в Firestore.
// Список — это поток: любое изменение (в приложении или в консоли Firebase)
// приходит сюда само, без ручного обновления.
interface TransactionRepository {
    fun observeTransactions(): Flow<List<Transaction>>

    suspend fun addTransaction(transaction: Transaction)

    suspend fun updateTransaction(transaction: Transaction)

    suspend fun deleteTransaction(id: String)
}
