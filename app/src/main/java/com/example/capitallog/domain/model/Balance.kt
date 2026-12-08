package com.example.capitallog.domain.model

// DOMAIN. Главное бизнес-правило: баланс не может уйти в минус.

// Баланс = все доходы минус все расходы.
fun List<Transaction>.balance(): Double =
    sumOf { if (it.type == TransactionType.Income) it.amount else -it.amount }

// Каким станет баланс, если сохранить операцию.
// При редактировании старая версия операции (тот же id) сначала убирается из подсчёта.
fun List<Transaction>.balanceAfterSaving(transaction: Transaction): Double {
    val others = if (transaction.id.isBlank()) this else filter { it.id != transaction.id }
    return (others + transaction).balance()
}

// Название операции по умолчанию (если заметка пустая).
// В базе хранится этот ключ, а на экране он переводится на язык приложения.
const val DEFAULT_TRANSACTION_TITLE = "New transaction"
