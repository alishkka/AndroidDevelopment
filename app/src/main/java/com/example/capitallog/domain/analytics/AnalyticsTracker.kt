package com.example.capitallog.domain.analytics

import com.example.capitallog.domain.model.TransactionType

// SIS7 Step 7: ViewModel и экраны логируют события через интерфейс,
// поэтому их можно тестировать без Firebase.
// В события не попадают личные данные: ни email, ни суммы, ни тексты заметок.
interface AnalyticsTracker {
    fun logScreenView(screenName: String)
    fun logTransactionAdded(type: TransactionType)
    fun logTransactionUpdated(type: TransactionType)
    fun logTransactionDeleted(type: TransactionType)
}

object AnalyticsScreens {
    const val Login = "login"
    const val Transactions = "transactions"
    const val TransactionDetail = "transaction_detail"
    const val AddTransaction = "add_transaction"
    const val EditTransaction = "edit_transaction"
    const val InvestmentCalculator = "investment_calculator"
    const val ExchangeRates = "exchange_rates"
}
