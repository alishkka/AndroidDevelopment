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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun AddTransactionScreen(
    onBack: () -> Unit,
    onSave: (Transaction) -> Unit,
) {
    // Each input is observable Compose state, so the form updates immediately.
    var type by remember { mutableStateOf(TransactionType.Expense) }
    var amount by remember { mutableStateOf("34.80") }
    var category by remember { mutableStateOf("Food") }
    var date by remember { mutableStateOf("Sep 29, 2026") }
    var note by remember { mutableStateOf("Weekly groceries") }
    // Invalid text becomes null and prevents the form from being submitted.
    val parsedAmount = amount.toDoubleOrNull()

    Scaffold(
        topBar = { FinTopBar(title = "Add transaction", onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                CategoryChip(
                    label = "Income",
                    selected = type == TransactionType.Income,
                    onClick = { type = TransactionType.Income },
                )
                CategoryChip(
                    label = "Expense",
                    selected = type == TransactionType.Expense,
                    onClick = { type = TransactionType.Expense },
                )
            }
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount") },
                prefix = { Text("$") },
                isError = amount.isNotEmpty() && parsedAmount == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            SectionHeader("Category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                items(transactionCategories.drop(1)) { item ->
                    CategoryChip(
                        label = item,
                        selected = category == item,
                        onClick = { category = item },
                    )
                }
            }
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Date") },
                singleLine = true,
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Note") },
                minLines = 3,
                maxLines = 4,
            )
            Spacer(Modifier.height(Spacing.small))
            Button(
                onClick = {
                    // The screen returns a new model through a callback; navigation owns the list.
                    onSave(
                        Transaction(
                            id = "TXN-${System.currentTimeMillis()}",
                            title = note.ifBlank { "New transaction" },
                            category = category,
                            amount = parsedAmount ?: 0.0,
                            date = date,
                            note = note,
                            type = type,
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
                enabled = parsedAmount != null && parsedAmount > 0.0 && date.isNotBlank(),
            ) {
                Text("Save transaction")
            }
            Text(
                "You can edit this transaction later.",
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
    CapitalLogTheme { AddTransactionScreen({}, {}) }
}
