package com.example.capitallog.di

import com.example.capitallog.data.analytics.FirebaseAnalyticsTracker
import com.example.capitallog.data.notification.AndroidReminderNotifier
import com.example.capitallog.data.notification.ReminderNotifier
import com.example.capitallog.data.repository.AuthRepositoryImpl
import com.example.capitallog.data.repository.ExchangeRateRepositoryImpl
import com.example.capitallog.data.repository.TransactionRepositoryImpl
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.repository.AuthRepository
import com.example.capitallog.domain.repository.ExchangeRateRepository
import com.example.capitallog.domain.repository.TransactionRepository
import com.example.capitallog.presentation.auth.AuthViewModel
import com.example.capitallog.presentation.screens.AddTransactionViewModel
import com.example.capitallog.presentation.screens.InvestmentCalculatorViewModel
import com.example.capitallog.presentation.screens.InvestmentReminderViewModel
import com.example.capitallog.presentation.screens.TransactionsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Repositories: bound to their interfaces
    single<ExchangeRateRepository> { ExchangeRateRepositoryImpl(get()) }
    // FirebaseFirestore + FirebaseAuth
    single<TransactionRepository> { TransactionRepositoryImpl(get(), get()) }
    // FirebaseAuth + FirebaseFirestore + FirebaseMessaging
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    // FirebaseAnalytics
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single<ReminderNotifier> { AndroidReminderNotifier(androidContext()) }

    // ViewModels
    viewModel { TransactionsViewModel(get(), get()) }
    viewModel { AddTransactionViewModel() }
    viewModel { InvestmentCalculatorViewModel() }
    viewModel { InvestmentReminderViewModel(get()) }
    viewModel { AuthViewModel(get()) }
}
