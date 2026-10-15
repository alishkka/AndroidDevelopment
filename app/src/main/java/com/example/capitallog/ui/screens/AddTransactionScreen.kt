package com.example.capitallog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.data.transactionCategories
import com.example.capitallog.model.Transaction
import com.example.capitallog.model.TransactionType
import com.example.capitallog.ui.components.CategoryChip
import com.example.capitallog.ui.components.FinTopBar
import com.example.capitallog.ui.components.SectionHeader
import com.example.capitallog.ui.theme.CapitalLogTheme
import com.example.capitallog.ui.theme.Spacing

@Composable
fun AddTransactionRoute(onBack: () -> Unit, onSave: (Transaction) -> Unit) {
    val viewModel: AddTransactionViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AddTransactionScreen(state, viewModel::onTypeChange, viewModel::onAmountChange,
        viewModel::onCategoryChange, viewModel::onDateChange, viewModel::onNoteChange,
        onBack, { viewModel.createTransaction()?.let(onSave) })
}

@Composable
fun AddTransactionScreen(
    uiState: AddTransactionUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Scaffold(
        topBar = { FinTopBar(title = "Add transaction", onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                CategoryChip(
                    label = "Income",
                    selected = uiState.type == TransactionType.Income,
                    onClick = { onTypeChange(TransactionType.Income) },
                )
                CategoryChip(
                    label = "Expense",
                    selected = uiState.type == TransactionType.Expense,
                    onClick = { onTypeChange(TransactionType.Expense) },
                )
            }
            OutlinedTextField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount") },
                prefix = { Text("$") },
                isError = uiState.amountError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            SectionHeader("Category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                items(transactionCategories.drop(1)) { item ->
                    CategoryChip(
                        label = item,
                        selected = uiState.category == item,
                        onClick = { onCategoryChange(item) },
                    )
                }
            }
            OutlinedTextField(
                value = uiState.date,
                onValueChange = onDateChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Date") },
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Note") },
                minLines = 3,
                maxLines = 4,
            )
            Spacer(Modifier.height(Spacing.small))
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
                enabled = uiState.canSave,
            ) {
                Text("Save transaction")
            }
            Text(
                "Your entries stay available while the app is running.",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddTransactionScreenPreview() {
    CapitalLogTheme { AddTransactionScreen(AddTransactionUiState(), {}, {}, {}, {}, {}, {}, {}) }
}
