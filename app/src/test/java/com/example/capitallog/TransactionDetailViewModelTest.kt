package com.example.capitallog

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import com.example.capitallog.presentation.screens.AddTransactionViewModel
import com.example.capitallog.presentation.screens.TransactionDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionDetailViewModelTest {

    private class FakeRepository : TransactionRepository {
        val items = MutableStateFlow(
            listOf(Transaction("t1", "Lunch", "Food", 12.5, "2026-12-01", "Lunch", TransactionType.Expense)),
        )
        override fun observeTransactions() = items
        override suspend fun addTransaction(transaction: Transaction) = Unit
        override suspend fun updateTransaction(transaction: Transaction) = Unit
        override suspend fun deleteTransaction(id: String) = Unit
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun detailShowsTransactionById() = runTest(UnconfinedTestDispatcher()) {
        val repo = FakeRepository()
        val vm = TransactionDetailViewModel("t1", GetTransactionUseCase(repo))
        backgroundScope.launch { vm.uiState.collect {} }

        assertEquals("Lunch", vm.uiState.value.transaction?.title)
        assertFalse(vm.uiState.value.isLoading)

        // Операцию удалили — экран показывает «не найдено».
        repo.items.value = emptyList()
        assertNull(vm.uiState.value.transaction)
    }

    @Test fun editFormIsFilledFromRepository() = runTest(UnconfinedTestDispatcher()) {
        val vm = AddTransactionViewModel(
            initialType = TransactionType.Income,
            editingId = "t1",
            getTransaction = GetTransactionUseCase(FakeRepository()),
        )
        val state = vm.uiState.value
        assertEquals("t1", state.editingId)
        assertEquals(TransactionType.Expense, state.type)
        assertEquals("12.5", state.amount)
    }
}
