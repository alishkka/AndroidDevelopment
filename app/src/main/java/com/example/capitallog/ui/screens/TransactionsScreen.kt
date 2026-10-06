package com.example.capitallog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.data.sampleTransactions
import com.example.capitallog.data.transactionCategories
import com.example.capitallog.model.Transaction
import com.example.capitallog.model.TransactionType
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
    transactions: List<Transaction>,
    onTransactionClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onInvestmentClick: () -> Unit,
) {
    // remember keeps the selected filter during recomposition.
    var selectedCategory by remember { mutableStateOf("All") }
    // The UI always receives either the complete list or the selected category.
    val filteredTransactions = if (selectedCategory == "All") {
        transactions
    } else {
        transactions.filter { it.category == selectedCategory }
    }
    val income = transactions.filter { it.type == TransactionType.Income }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == TransactionType.Expense }.sumOf { it.amount }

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
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        },
    ) { innerPadding ->
        // LazyColumn composes only visible list items, which is efficient for long lists.
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(
                start = Spacing.medium,
                end = Spacing.medium,
                bottom = Spacing.large,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
        ) {
            item {
                Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelSmall)
                Text(
                    money(income - expenses),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(Spacing.small))
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                ) {
                    SummaryCard("Income", income, true, Modifier.weight(1f))
                    SummaryCard("Expenses", expenses, false, Modifier.weight(1f))
                }
            }
            item {
                // Categories scroll horizontally without taking extra vertical space.
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    items(transactionCategories) { category ->
                        CategoryChip(
                            label = category,
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                        )
                    }
                }
            }
            item {
                SectionHeader("Recent activity", "${filteredTransactions.size} items")
            }
            if (filteredTransactions.isEmpty()) {
                // A friendly empty state is shown instead of a blank screen.
                item { EmptyTransactions() }
            } else {
                // A stable ID helps Compose reuse the correct item during updates.
                items(filteredTransactions, key = { it.id }) { transaction ->
                    TransactionCard(
                        transaction = transaction,
                        onClick = { onTransactionClick(transaction.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    amount: Double,
    positive: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (positive) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Column(Modifier.padding(Spacing.medium)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                money(amount),
                style = MaterialTheme.typography.titleMedium,
                color = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun money(amount: Double): String = String.format(Locale.US, "$%,.2f", amount)

@Preview(showBackground = true)
@Composable
private fun TransactionsScreenPreview() {
    CapitalLogTheme {
        TransactionsScreen(sampleTransactions, {}, {}, {})
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsScreenDarkPreview() {
    CapitalLogTheme(darkTheme = true) {
        TransactionsScreen(sampleTransactions, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SummaryCardPreview() {
    CapitalLogTheme { SummaryCard("Income", 365.0, true) }
}
