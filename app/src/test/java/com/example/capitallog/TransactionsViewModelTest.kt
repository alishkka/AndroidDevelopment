package com.example.capitallog

import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.domain.usecase.AddTransactionUseCase
import com.example.capitallog.domain.usecase.DeleteTransactionUseCase
import com.example.capitallog.domain.usecase.ObserveTransactionsUseCase
import com.example.capitallog.domain.usecase.SummarizeTransactionsUseCase
import com.example.capitallog.domain.usecase.UpdateTransactionUseCase
import com.example.capitallog.presentation.screens.TransactionsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {

    // Фейк вместо Firestore: MutableStateFlow ведёт себя как snapshots() — шлёт новый список.
    private class FakeRepository : TransactionRepository {
        val items = MutableStateFlow<List<Transaction>>(emptyList())
        var fail = false
        override fun observeTransactions(): Flow<List<Transaction>> =
            if (fail) flow { throw IllegalStateException("PERMISSION_DENIED") } else items
        override suspend fun addTransaction(transaction: Transaction) {
            items.value = listOf(transaction.copy(id = "id${items.value.size}")) + items.value
        }
        override suspend fun updateTransaction(transaction: Transaction) {
            items.value = items.value.map { if (it.id == transaction.id) transaction else it }
        }
        override suspend fun deleteTransaction(id: String) {
            items.value = items.value.filterNot { it.id == id }
        }
    }

    private class FakeAnalytics : AnalyticsTracker {
        val events = mutableListOf<String>()
        override fun logScreenView(screenName: String) { events += "screen:$screenName" }
        override fun logTransactionAdded(type: TransactionType) { events += "added:$type" }
        override fun logTransactionUpdated(type: TransactionType) { events += "updated:$type" }
        override fun logTransactionDeleted(type: TransactionType) { events += "deleted:$type" }
    }

    private fun tx(title: String, amount: Double, type: TransactionType) =
        Transaction("", title, "Food", amount, "2026-11-30", "", type)

    private fun viewModel(repo: TransactionRepository, analytics: AnalyticsTracker) = TransactionsViewModel(
        ObserveTransactionsUseCase(repo),
        AddTransactionUseCase(repo),
        UpdateTransactionUseCase(repo),
        DeleteTransactionUseCase(repo),
        SummarizeTransactionsUseCase(),
        analytics,
    )

    @Test fun invalidTransactionIsRejectedAndShownAsError() = runTest {
        val repo = FakeRepository()
        val vm = viewModel(repo, FakeAnalytics())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTransaction(tx("Broken", -5.0, TransactionType.Expense))
        assertTrue(repo.items.value.isEmpty())
        assertTrue(vm.uiState.value.actionFailed)
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun liveUpdatesAddUpdateDeleteAndLogEvents() = runTest {
        val repo = FakeRepository()
        val analytics = FakeAnalytics()
        val vm = viewModel(repo, analytics)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTransaction(tx("Salary", 100.0, TransactionType.Income))
        vm.onAddTransaction(tx("Lunch", 30.0, TransactionType.Expense))
        assertEquals(2, vm.uiState.value.transactions.size)
        assertEquals(70.0, vm.uiState.value.income - vm.uiState.value.expenses, 0.001)

        val lunch = vm.uiState.value.transactions.first { it.title == "Lunch" }
        vm.onUpdateTransaction(lunch.copy(amount = 50.0))
        assertEquals(50.0, vm.uiState.value.expenses, 0.001)

        vm.onDeleteTransaction(lunch)
        assertEquals(1, vm.uiState.value.transactions.size)
        assertEquals(
            listOf("added:Income", "added:Expense", "updated:Expense", "deleted:Expense"),
            analytics.events,
        )
    }

    @Test fun errorInFlowIsCaughtAndShown() = runTest {
        val repo = FakeRepository().apply { fail = true }
        val vm = viewModel(repo, FakeAnalytics())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertTrue(vm.uiState.value.hasError)
        assertFalse(vm.uiState.value.isLoading)

        repo.fail = false
        vm.onRetry()
        assertFalse(vm.uiState.value.hasError)
    }
}
