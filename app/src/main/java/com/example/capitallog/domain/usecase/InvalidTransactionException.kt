package com.example.capitallog.domain.usecase

import com.example.capitallog.domain.model.Transaction
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

// Операция не прошла проверку: сумма, дата или название некорректны.
class InvalidTransactionException(message: String) : IllegalArgumentException(message)

// Дата строго в формате ГГГГ-ММ-ДД (например 2026-12-08).
// SimpleDateFormat, а не java.time: minSdk 24, а java.time есть только с API 26.
fun isValidDate(date: String): Boolean {
    val value = date.trim()
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return false
    return try {
        // isLenient = false: 2026-13-45 не превратится «тихо» в другую дату.
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value)
        true
    } catch (e: ParseException) {
        false
    }
}

// Общие правила для новой и отредактированной операции.
internal fun Transaction.validated(): Transaction {
    val cleaned = copy(title = title.trim(), note = note.trim(), date = date.trim())
    if (!cleaned.amount.isFinite() || cleaned.amount <= 0.0) {
        throw InvalidTransactionException("Amount must be positive")
    }
    if (!isValidDate(cleaned.date)) throw InvalidTransactionException("Date must be YYYY-MM-DD")
    if (cleaned.title.isBlank()) throw InvalidTransactionException("Title is required")
    return cleaned
}
