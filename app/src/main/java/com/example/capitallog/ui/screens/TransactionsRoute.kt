package com.example.capitallog.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import android.content.pm.ApplicationInfo

@Composable
fun TransactionsRoute(
    viewModel: TransactionsViewModel,

    onTransactionClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onInvestmentClick: () -> Unit,
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDebug = LocalContext.current.applicationInfo.flags and
        ApplicationInfo.FLAG_DEBUGGABLE != 0

    TransactionsScreen(
        uiState = uiState,

        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::onRetry,

        onTransactionClick = onTransactionClick,
        onAddClick = onAddClick,
        onInvestmentClick = onInvestmentClick,
        onSimulateError = if (isDebug) viewModel::simulateError else null,
    )
}
