package com.example.capitallog.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.example.capitallog.domain.analytics.AnalyticsScreens
import com.example.capitallog.domain.analytics.AnalyticsTracker
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.presentation.localization.AppLanguage

@Composable
fun TransactionsRoute(
    viewModel: TransactionsViewModel,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onAddClick: (TransactionType) -> Unit,
    onInvestmentClick: () -> Unit,
    onRatesClick: () -> Unit,
    onSignOut: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val analytics: AnalyticsTracker = koinInject()
    // SIS7 Step 7: SCREEN_VIEW логируем один раз при открытии экрана.
    LaunchedEffect(Unit) { analytics.logScreenView(AnalyticsScreens.Transactions) }

    TransactionsScreen(
        uiState = uiState,
        language = language,
        onLanguageChange = onLanguageChange,
        isDarkTheme = isDarkTheme,
        onThemeToggle = onThemeToggle,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::onRetry,
        onTransactionClick = onTransactionClick,
        onAddClick = onAddClick,
        onInvestmentClick = onInvestmentClick,
        onRatesClick = onRatesClick,
        onSignOut = onSignOut,
        onDismissActionError = viewModel::onDismissActionError,
    )
}
