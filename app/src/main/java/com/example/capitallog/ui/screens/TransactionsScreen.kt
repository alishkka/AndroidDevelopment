package com.example.capitallog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.data.sampleTransactions
import com.example.capitallog.data.transactionCategories
import com.example.capitallog.ui.components.CategoryChip
import com.example.capitallog.ui.components.EmptyTransactions
import com.example.capitallog.ui.components.FinTopBar
import com.example.capitallog.ui.components.SectionHeader
import com.example.capitallog.ui.components.TransactionCard
import com.example.capitallog.ui.theme.CapitalLogTheme
import com.example.capitallog.ui.theme.Spacing
import java.util.Locale

@Composable
fun TransactionsScreen(
    // Все данные, необходимые для отображения экрана.
    uiState: TransactionsUiState,

    // Экран сообщает о действиях через функции.
    // Он не знает, как ViewModel обрабатывает эти действия.
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRetry: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onInvestmentClick: () -> Unit,
    onSimulateError: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            FinTopBar(
                title = "FinTracker",
                actionLabel = "Invest",
                onAction = onInvestmentClick,
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = Spacing.medium,
                end = Spacing.medium,
                bottom = Spacing.large,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
        ) {
            item {
                // Суммы уже рассчитаны во ViewModel.
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.medium),
                        verticalArrangement =
                            Arrangement.spacedBy(Spacing.small),
                    ) {
                        Text(
                            text = "AVAILABLE BALANCE",
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = money(uiState.income - uiState.expenses),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = "Income: ${money(uiState.income)}",
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Expenses: ${money(uiState.expenses)}",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    // Значение приходит из ViewModel.
                    value = uiState.searchQuery,

                    // Изменение текста отправляется во ViewModel.
                    onValueChange = onSearchChange,

                    label = { Text("Search transactions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(Spacing.small),
                ) {
                    items(transactionCategories) { category ->
                        CategoryChip(
                            label = category,
                            selected = uiState.selectedCategory == category,

                            // Сообщаем, какую категорию выбрали.
                            onClick = { onCategorySelected(category) },
                        )
                    }
                }
            }

            // Только debug-сборка получает это действие от Route.
            if (onSimulateError != null) {
                item {
                    TextButton(onClick = onSimulateError) {
                        Text("Test loading error")
                    }
                }
            }

            // Выбираем, какое состояние показать.
            // Здесь только отображение — список уже отфильтрован.
            when {
                uiState.isLoading -> {
                    item {
                        Column(
                            modifier = Modifier.padding(Spacing.medium),
                            verticalArrangement =
                                Arrangement.spacedBy(Spacing.small),
                        ) {
                            CircularProgressIndicator()
                            Text("Loading transactions…")
                        }
                    }
                }

                uiState.error != null -> {
                    item {
                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(Spacing.small),
                        ) {
                            Text(
                                text = uiState.error,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Button(onClick = onRetry) {
                                Text("Retry")
                            }
                        }
                    }
                }

                uiState.transactions.isEmpty() -> {
                    item {
                        EmptyTransactions()
                    }
                }

                else -> {
                    item {
                        SectionHeader(
                            "Recent activity",
                            "${uiState.transactions.size} items",
                        )
                    }

                    items(
                        items = uiState.transactions,
                        key = { it.id },
                    ) { transaction ->
                        TransactionCard(
                            transaction = transaction,
                            onClick = {
                                onTransactionClick(transaction.id)
                            },
                        )
                    }
                }
            }
        }
    }
}

// Форматирование числа для показа.
// Это оформление текста, поэтому оно может оставаться в UI.
private fun money(amount: Double): String =
    String.format(Locale.US, "$%,.2f", amount)

// Общая обёртка для Preview.
// Передаём пустые обработчики: в Preview действия не нужны.
@Composable
private fun TransactionsPreviewContent(
    state: TransactionsUiState,
    darkTheme: Boolean = false,
) {
    CapitalLogTheme(darkTheme = darkTheme) {
        TransactionsScreen(
            uiState = state,
            onSearchChange = {},
            onCategorySelected = {},
            onRetry = {},
            onTransactionClick = {},
            onAddClick = {},
            onInvestmentClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(isLoading = true),
    )
}

@Preview(showBackground = true)
@Composable
private fun ContentPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(
            transactions = sampleTransactions,
            income = 365.0,
            expenses = 166.89,
            isLoading = false,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(isLoading = false),
    )
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(
            isLoading = false,
            error = "Could not load transactions.",
        ),
    )
}

@Preview(
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun DarkContentPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(
            transactions = sampleTransactions,
            income = 365.0,
            expenses = 166.89,
            isLoading = false,
        ),
        darkTheme = true,
    )
}
