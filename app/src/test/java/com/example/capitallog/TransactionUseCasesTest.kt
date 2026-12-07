package com.example.capitallog

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.domain.usecase.AddTransactionUseCase
import com.example.capitallog.domain.usecase.DeleteTransactionUseCase
import com.example.capitallog.domain.usecase.InvalidTransactionException
import com.example.capitallog.domain.usecase.SummarizeTransactionsUseCase
import com.example.capitallog.domain.usecase.UpdateTransactionUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionUseCasesTest {

    private class RecordingRepository : TransactionRepository {
        val added = mutableListOf<Transaction>()
        val updated = mutableListOf<Transaction>()
        override fun observeTransactions(): Flow<List<Transaction>> = emptyFlow()
        override suspend fun addTransaction(transaction: Transaction) { added += transaction }
        override suspend fun updateTransaction(transaction: Transaction) { updated += transaction }
        override suspend fun deleteTransaction(id: String) = Unit
    }

    private fun tx(amount: Double, category: String = "Food", type: TransactionType = TransactionType.Expense) =
        Transaction("", "  Lunch  ", category, amount, "2026-12-01", " note ", type)

    @Test fun addTrimsTextAndSaves() = runTest {
        val repo = RecordingRepository()
        AddTransactionUseCase(repo)(tx(12.5))
        assertEquals("Lunch", repo.added.single().title)
        assertEquals("note", repo.added.single().note)
    }

    @Test fun addRejectsNonPositiveAmount() = runTest {
        val repo = RecordingRepository()
        val error = runCatching { AddTransactionUseCase(repo)(tx(0.0)) }.exceptionOrNull()
        assertTrue(error is InvalidTransactionException)
        assertTrue(repo.added.isEmpty())
    }

    @Test fun updateRequiresId() = runTest {
        val repo = RecordingRepository()
        val error = runCatching { UpdateTransactionUseCase(repo)(tx(10.0)) }.exceptionOrNull()
        assertTrue(error is InvalidTransactionException)
        assertTrue(repo.updated.isEmpty())
    }

    @Test fun summaryCountsIncomeExpensesAndShares() {
        val summary = SummarizeTransactionsUseCase()(
            listOf(
                tx(100.0, "Income", TransactionType.Income),
                tx(30.0, "Food"),
                tx(10.0, "Transport"),
            ),
        )
        assertEquals(100.0, summary.income, 0.0)
        assertEquals(40.0, summary.expenses, 0.0)
        assertEquals(60.0, summary.balance, 0.0)
        assertEquals(listOf("Food", "Transport"), summary.categoryShares.map { it.category })
        assertEquals(0.75f, summary.categoryShares.first().fraction, 0.001f)
    }

    @Test fun deleteRequiresId() = runTest {
        val error = runCatching { DeleteTransactionUseCase(RecordingRepository())("") }.exceptionOrNull()
        assertTrue(error is InvalidTransactionException)
    }
}
