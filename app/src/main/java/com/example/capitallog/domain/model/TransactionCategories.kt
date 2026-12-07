package com.example.capitallog.domain.model

// Ключи категорий. Экран показывает их перевод (categoryLabel), а хранится сам ключ.

// Куда уходят деньги.
val expenseCategories = listOf("Food", "Transport", "Study", "Housing", "Other")

// Откуда приходят деньги: у дохода свои категории, «Еда» или «Транспорт» тут не подходят.
val incomeCategories = listOf("Salary", "Scholarship", "Freelance", "Gift", "Other")

// Категории, которые можно выбрать в форме для данного типа операции.
fun categoriesFor(type: TransactionType): List<String> = when (type) {
    TransactionType.Expense -> expenseCategories
    TransactionType.Income -> incomeCategories
}

// Фильтры на главном экране: «Все» + категории расходов и доходов без повторов.
val transactionCategories = (listOf("All") + expenseCategories + incomeCategories).distinct()
