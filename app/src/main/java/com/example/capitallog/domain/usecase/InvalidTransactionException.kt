package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction

// Операция не прошла проверку: сумма, дата или название некорректны.
class InvalidTransactionException(message: String) : IllegalArgumentException(message)

// Общие правила для новой и отредактированной операции.
internal fun Transaction.validated(): Transaction {
    val cleaned = copy(title = title.trim(), note = note.trim())
    if (!cleaned.amount.isFinite() || cleaned.amount <= 0.0) {
        throw InvalidTransactionException("Amount must be positive")
    }
    if (cleaned.date.isBlank()) throw InvalidTransactionException("Date is required")
    if (cleaned.title.isBlank()) throw InvalidTransactionException("Title is required")
    return cleaned
}
