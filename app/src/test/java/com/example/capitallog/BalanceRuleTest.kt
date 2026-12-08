package com.example.capitallog

import com.example.capitallog.domain.model.DEFAULT_TRANSACTION_TITLE
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import com.example.capitallog.domain.usecase.ObserveTransactionsUseCase
import com.example.capitallog.domain.usecase.isValidDate
import com.example.capitallog.presentation.screens.AddTransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Главное бизнес-правило: баланс не уходит в минус.
@OptIn(ExperimentalCoroutinesApi::class)
class BalanceRuleTest {

    private class FakeRepository(items: List<Transaction>) : TransactionRepository {
        val items = MutableStateFlow(items)
        override fun observeTransactions() = items
        override suspend fun addTransaction(transaction: Transaction) = Unit
        override suspend fun updateTransaction(transaction: Transaction) = Unit
        override suspend fun deleteTransaction(id: String) = Unit
    }

    // Баланс 99.60: доход 250, расходы 150.40.
    private val history = listOf(
        Transaction("i1", "Scholarship", "Scholarship", 250.0, "2026-12-01", "", TransactionType.Income),
        Transaction("e1", "Food", "Food", 150.4, "2026-12-02", "", TransactionType.Expense),
    )

    private fun form(editingId: String? = null): AddTransactionViewModel {
        val repo = FakeRepository(history)
        return AddTransactionViewModel(
            initialType = TransactionType.Expense,
            editingId = editingId,
            getTransaction = GetTransactionUseCase(repo),
            observeTransactions = ObserveTransactionsUseCase(repo),
        )
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun expenseLargerThanBalanceIsRejected() {
        val vm = form()
        assertEquals(99.6, vm.uiState.value.availableBalance, 0.001)
        vm.onAmountChange("100")
        assertTrue(vm.uiState.value.insufficientFunds)
        assertFalse(vm.uiState.value.canSave)
        assertNull(vm.createTransaction())
    }

    @Test fun expenseEqualToBalanceIsAllowed() {
        val vm = form()
        vm.onAmountChange("99.60")
        assertFalse(vm.uiState.value.insufficientFunds)
        val saved = vm.createTransaction()
        assertNotNull(saved)
        // Без заметки сохраняется ключ, который экран переведёт на язык приложения.
        assertEquals(DEFAULT_TRANSACTION_TITLE, saved?.title)
    }

    @Test fun editingExpenseCountsItsOldAmount() {
        // Редактируем расход 150.40: на него доступно 99.60 + 150.40 = 250.
        val vm = form(editingId = "e1")
        vm.onAmountChange("250")
        assertTrue(vm.uiState.value.canSave)
        vm.onAmountChange("250.01")
        assertTrue(vm.uiState.value.insufficientFunds)
    }

    @Test fun lowerIncomeCannotMakeBalanceNegative() {
        // Доход 250 нельзя уменьшить до 100: расходов уже 150.40.
        val vm = form(editingId = "i1")
        vm.onAmountChange("100")
        assertTrue(vm.uiState.value.insufficientFunds)
    }

    @Test fun dateMustBeRealAndFormatted() {
        assertTrue(isValidDate("2026-12-08"))
        assertFalse(isValidDate("2-12-07"))
        assertFalse(isValidDate("2026-13-45"))
    }
}
