package com.example.capitallog.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.R
import com.example.capitallog.data.repository.transactionCategories
import com.example.capitallog.domain.analytics.AnalyticsScreens
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.Transaction
import org.koin.compose.koinInject
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.presentation.components.CategoryChip
import com.example.capitallog.presentation.components.FinTopBar
import com.example.capitallog.presentation.components.SectionHeader
import com.example.capitallog.presentation.components.categoryLabel
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddTransactionRoute(
    initialType: TransactionType,
    onBack: () -> Unit,
    onSave: (Transaction) -> Unit,
    // Не null — редактируем эту операцию (SIS7: update в Firestore).
    editing: Transaction? = null,
    isEditMode: Boolean = false,
) {
    val viewModel: AddTransactionViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val defaultTitle = stringResource(R.string.new_transaction)

    val analytics: AnalyticsTracker = koinInject()
    LaunchedEffect(Unit) {
        analytics.logScreenView(
            if (isEditMode) AnalyticsScreens.EditTransaction else AnalyticsScreens.AddTransaction,
        )
    }

    // Начальные данные применяем один раз, а не при каждом повороте экрана.
    // В режиме редактирования ждём, пока операция придёт из Firestore.
    var typeApplied by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(editing) {
        if (typeApplied) return@LaunchedEffect
        if (editing != null) {
            viewModel.startEditing(editing)
            typeApplied = true
        } else if (!isEditMode) {
            viewModel.onTypeChange(initialType)
            typeApplied = true
        }
    }

    AddTransactionScreen(state, viewModel::onTypeChange, viewModel::onAmountChange,
        viewModel::onCategoryChange, viewModel::onDateChange, viewModel::onNoteChange,
        onBack, { viewModel.createTransaction(defaultTitle)?.let(onSave) })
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
        topBar = {
            FinTopBar(
                title = stringResource(
                    if (uiState.editingId != null) R.string.edit_title else R.string.add_title,
                ),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState()).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                CategoryChip(
                    label = stringResource(R.string.type_income),
                    selected = uiState.type == TransactionType.Income,
                    onClick = { onTypeChange(TransactionType.Income) },
                )
                CategoryChip(
                    label = stringResource(R.string.type_expense),
                    selected = uiState.type == TransactionType.Expense,
                    onClick = { onTypeChange(TransactionType.Expense) },
                )
            }
            OutlinedTextField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.label_amount)) },
                prefix = { Text("$") },
                isError = uiState.amountError,
                // Сообщение об ошибке прямо под полем.
                supportingText = if (uiState.amountError) {
                    { Text(stringResource(R.string.amount_error)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Box(Modifier.fillMaxWidth()) {
                SectionHeader(stringResource(R.string.label_category))
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                items(transactionCategories.drop(1), key = { it }) { item ->
                    CategoryChip(
                        label = categoryLabel(item),
                        selected = uiState.category == item,
                        onClick = { onCategoryChange(item) },
                    )
                }
            }
            OutlinedTextField(
                value = uiState.date,
                onValueChange = onDateChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.label_date)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.label_note)) },
                minLines = 3,
                maxLines = 4,
            )
            Spacer(Modifier.height(Spacing.small))
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
                enabled = uiState.canSave,
            ) {
                Text(stringResource(R.string.save_transaction))
            }
            Text(
                stringResource(R.string.add_hint),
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
