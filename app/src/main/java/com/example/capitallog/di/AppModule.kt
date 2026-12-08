package com.example.capitallog.di

import com.example.capitallog.data.analytics.FirebaseAnalyticsTracker
import com.example.capitallog.data.notification.AndroidReminderNotifier
import com.example.capitallog.domain.notification.ReminderNotifier
import com.example.capitallog.data.repository.AuthRepositoryImpl
import com.example.capitallog.data.repository.ExchangeRateRepositoryImpl
import com.example.capitallog.data.repository.SettingsRepositoryImpl
import com.example.capitallog.data.repository.TransactionRepositoryImpl
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.repository.AuthRepository
import com.example.capitallog.domain.repository.ExchangeRateRepository
import com.example.capitallog.domain.repository.SettingsRepository
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.domain.usecase.AddTransactionUseCase
import com.example.capitallog.domain.usecase.DeleteTransactionUseCase
import com.example.capitallog.domain.usecase.GetTransactionUseCase
import com.example.capitallog.domain.usecase.ObserveExchangeRatesUseCase
import com.example.capitallog.domain.usecase.ObserveTransactionsUseCase
import com.example.capitallog.domain.usecase.SummarizeTransactionsUseCase
import com.example.capitallog.domain.usecase.UpdateTransactionUseCase
import com.example.capitallog.domain.usecase.RefreshExchangeRatesUseCase
import com.example.capitallog.presentation.auth.AuthViewModel
import com.example.capitallog.presentation.rates.ExchangeRatesViewModel
import com.example.capitallog.presentation.screens.AddTransactionViewModel
import com.example.capitallog.presentation.settings.SettingsViewModel
import com.example.capitallog.presentation.screens.InvestmentCalculatorViewModel
import com.example.capitallog.presentation.screens.TransactionDetailViewModel
import com.example.capitallog.presentation.screens.InvestmentReminderViewModel
import com.example.capitallog.presentation.screens.TransactionsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Repositories: bound to their interfaces
    // ExchangeRateApi (Retrofit) + ExchangeRateDao (Room)
    single<ExchangeRateRepository> { ExchangeRateRepositoryImpl(get(), get()) }
    // FirebaseFirestore + FirebaseAuth
    single<TransactionRepository> { TransactionRepositoryImpl(get(), get()) }
    // FirebaseAuth + FirebaseFirestore + FirebaseMessaging
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    // FirebaseAnalytics
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<ReminderNotifier> { AndroidReminderNotifier(androidContext()) }

    // Use cases
    factory { ObserveExchangeRatesUseCase(get()) }
    factory { RefreshExchangeRatesUseCase(get()) }
    factory { ObserveTransactionsUseCase(get()) }
    factory { AddTransactionUseCase(get()) }
    factory { UpdateTransactionUseCase(get()) }
    factory { DeleteTransactionUseCase(get()) }
    factory { GetTransactionUseCase(get()) }
    factory { SummarizeTransactionsUseCase() }

    // ViewModels
    viewModel { TransactionsViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { params ->
        AddTransactionViewModel(
            initialType = params.get(),
            editingId = params.getOrNull(),
            getTransaction = get(),
            observeTransactions = get(),
        )
    }
    viewModel { params -> TransactionDetailViewModel(transactionId = params.get(), getTransaction = get()) }
    viewModel { InvestmentCalculatorViewModel() }
    viewModel { InvestmentReminderViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { ExchangeRatesViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }
}
