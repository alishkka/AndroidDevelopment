package com.example.capitallog

import com.example.capitallog.presentation.screens.AddTransactionViewModel
import com.example.capitallog.presentation.screens.InvestmentCalculatorViewModel
import org.junit.Assert.*
import com.example.capitallog.domain.model.TransactionType
import org.junit.Test

class FinanceViewModelTest {
    @Test fun zeroInterestReturnsTotalDeposits() {
        val vm = InvestmentCalculatorViewModel()
        vm.onMonthlyChange("100")
        vm.onInterestChange("0")
        vm.onYearsChange("2")
        vm.onCalculate()
        assertEquals(2400.0, vm.uiState.value.result!!, 0.001)
    }

    @Test fun compoundInterestAndChartMatchDepositsAtMonthEnd() {
        val vm = InvestmentCalculatorViewModel()
        vm.onMonthlyChange("100")
        vm.onInterestChange("12")
        vm.onYearsChange("1")
        vm.onCalculate()
        assertEquals(1268.2503, vm.uiState.value.result!!, 0.001)
        assertEquals(listOf(0f, 1f), vm.uiState.value.growth)
    }

    @Test fun invalidCalculatorInputShowsErrorWithoutResult() {
        val vm = InvestmentCalculatorViewModel()
        vm.onMonthlyChange("NaN")
        vm.onCalculate()
        assertNotNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.result)
    }

    @Test fun formRejectsNegativeAmountAndAcceptsDecimalComma() {
        // Доход: баланс не мешает, проверяем только формат суммы.
        val vm = AddTransactionViewModel(initialType = TransactionType.Income)
        vm.onAmountChange("-10")
        assertFalse(vm.uiState.value.canSave)
        assertNull(vm.createTransaction())
        vm.onAmountChange("34,80")
        vm.onNoteChange("Groceries")
        val transaction = vm.createTransaction()!!
        assertEquals(34.8, transaction.amount, 0.001)
        assertEquals("Groceries", transaction.title)
    }

    @Test fun incomeAndExpenseHaveTheirOwnCategories() {
        val vm = AddTransactionViewModel(initialType = TransactionType.Income)
        // У дохода нет «Еды»: по умолчанию первая категория дохода.
        assertEquals("Scholarship", vm.uiState.value.category)

        vm.onTypeChange(TransactionType.Expense)
        assertEquals("Food", vm.uiState.value.category)

        // «Другое» есть в обоих списках — при смене типа выбор сохраняется.
        vm.onCategoryChange("Other")
        vm.onTypeChange(TransactionType.Income)
        assertEquals("Other", vm.uiState.value.category)
    }
}
