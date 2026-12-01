package com.example.capitallog.data.remote

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// SIS7 Step 4: так операция лежит в Firestore по пути users/{uid}/transactions/{id}.
// У каждого поля есть значение по умолчанию — Firestore создаёт объект пустым
// конструктором и потом заполняет поля из документа.
data class TransactionDocument(
    // id документа подставляет сам Firestore, в документ это поле не записывается.
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val note: String = "",
    // Enum храним строкой: "Income" / "Expense".
    val type: String = TransactionType.Expense.name,
    // Время ставит сервер — по нему сортируем список (новые сверху).
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// Data-модель → доменная модель (UI и ViewModel ничего не знают про Firestore).
fun TransactionDocument.toDomain() = Transaction(
    id = id,
    title = title,
    category = category,
    amount = amount,
    date = date,
    note = note,
    type = TransactionType.entries.firstOrNull { it.name == type } ?: TransactionType.Expense,
)

fun Transaction.toDocument() = TransactionDocument(
    title = title,
    category = category,
    amount = amount,
    date = date,
    note = note,
    type = type.name,
)
