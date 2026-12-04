package com.example.capitallog.domain.model

// Доля категории в общих расходах: fraction от 0 до 1.
data class CategoryShare(
    val category: String,
    val fraction: Float,
)

// Итоги по операциям: доходы, расходы и отчёт по категориям.
data class TransactionSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val categoryShares: List<CategoryShare> = emptyList(),
) {
    val balance: Double get() = income - expenses
}
