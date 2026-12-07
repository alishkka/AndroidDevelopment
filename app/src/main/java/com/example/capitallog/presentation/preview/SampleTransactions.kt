package com.example.capitallog.presentation.preview

// Демо-данные только для @Preview в Android Studio. В приложении данные идут из Firestore.

import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType

val sampleTransactions = listOf(
    Transaction("TXN-240929-017", "Campus library shift", "Salary", 240.00, "Sep 29, 2026", "Weekend library shift.", TransactionType.Income),
    Transaction("TXN-240929-018", "Fresh Market groceries", "Food", 34.80, "Sep 28, 2026", "Weekly groceries for the apartment.", TransactionType.Expense),
    Transaction("TXN-240927-011", "Metro weekly pass", "Transport", 28.00, "Sep 27, 2026", "Seven-day public transport pass.", TransactionType.Expense),
    Transaction("TXN-240926-009", "Introduction to Behavioral Economics textbook", "Study", 62.40, "Sep 26, 2026", "Required reading for the new semester.", TransactionType.Expense),
    Transaction("TXN-240925-006", "Corner cafe", "Food", 5.60, "Sep 25, 2026", "Coffee before class.", TransactionType.Expense),
    Transaction("TXN-240924-015", "Poster design project", "Freelance", 125.00, "Sep 24, 2026", "Freelance poster illustration.", TransactionType.Income),
    Transaction("TXN-240923-010", "Late-night ride home", "Transport", 12.90, "Sep 23, 2026", "Taxi after an evening study session.", TransactionType.Expense),
    Transaction("TXN-240922-004", "Studio printing", "Study", 9.50, "Sep 22, 2026", "Printed presentation boards.", TransactionType.Expense),
    Transaction("TXN-240921-013", "Noodle bar lunch", "Food", 8.70, "Sep 21, 2026", "Lunch with classmates.", TransactionType.Expense),
    Transaction("TXN-240920-008", "Music student plan", "Other", 4.99, "Sep 20, 2026", "Monthly music subscription.", TransactionType.Expense),
)
