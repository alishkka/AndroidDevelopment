package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.CategoryShare
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionSummary
import com.example.capitallog.domain.model.TransactionType

// Считает доходы, расходы и топ-5 категорий расходов с их долей.
class SummarizeTransactionsUseCase {
    operator fun invoke(transactions: List<Transaction>): TransactionSummary {
        val (incomeList, expenseList) = transactions.partition { it.type == TransactionType.Income }
        val income = incomeList.sumOf { it.amount }
        val expenses = expenseList.sumOf { it.amount }

        val shares = if (expenses > 0.0) {
            expenseList
                .groupBy { it.category }
                .map { (category, items) -> category to items.sumOf { it.amount } }
                .sortedByDescending { (_, sum) -> sum }
                .take(TOP_CATEGORIES)
                .map { (category, sum) -> CategoryShare(category, (sum / expenses).toFloat()) }
        } else {
            emptyList()
        }
        return TransactionSummary(income, expenses, shares)
    }

    private companion object {
        const val TOP_CATEGORIES = 5
    }
}
