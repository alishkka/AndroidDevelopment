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
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import com.example.capitallog.R
import com.example.capitallog.domain.model.categoriesFor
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
import org.koin.core.parameter.parametersOf

// editingId != null — редактируем существующую операцию (update в Firestore).
// Тип и id передаются во ViewModel через Koin parametersOf: форма заполняется один раз
// в init и переживает поворот экрана вместе с ViewModel.
@Composable
fun AddTransactionRoute(
    initialType: TransactionType,
    editingId: String?,
    onBack: () -> Unit,
    onSave: (Transaction) -> Unit,
    viewModel: AddTransactionViewModel = koinViewModel(
        parameters = { parametersOf(initialType, editingId) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val analytics: AnalyticsTracker = koinInject()
    LaunchedEffect(Unit) {
        analytics.logScreenView(
            if (editingId != null) AnalyticsScreens.EditTransaction else AnalyticsScreens.AddTransaction,
        )
    }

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
                isError = uiState.amountError || uiState.insufficientFunds,
                // Сообщение об ошибке прямо под полем.
                supportingText = when {
                    uiState.amountError -> {
                        { Text(stringResource(R.string.amount_error)) }
                    }
                    // Расход больше баланса — сохранять нельзя, баланс ушёл бы в минус.
                    uiState.insufficientFunds -> {
                        { Text(stringResource(R.string.insufficient_funds, money(uiState.availableBalance))) }
                    }
                    else -> null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Box(Modifier.fillMaxWidth()) {
                SectionHeader(stringResource(R.string.label_category))
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                // Категории зависят от типа: у дохода — зарплата, стипендия…, у расхода — еда, транспорт…
                items(categoriesFor(uiState.type), key = { it }) { item ->
                    CategoryChip(
                        label = categoryLabel(item),
                        selected = uiState.category == item,
                        onClick = { onCategoryChange(item) },
                    )
                }
            }
            // Дату не печатают руками — выбирают в календаре (DatePicker).
            DateField(date = uiState.date, isError = uiState.dateError, onDateChange = onDateChange)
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

private val dateFormat: SimpleDateFormat
    // DatePicker отдаёт миллисекунды в UTC, поэтому и формат в UTC — иначе дата «съедет» на день.
    get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun money(value: Double): String =
    (if (value < 0) "−" else "") + String.format(Locale.US, "$%,.2f", kotlin.math.abs(value))

// Поле даты только для чтения: нажатие открывает DatePickerDialog.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(date: String, isError: Boolean, onDateChange: (String) -> Unit) {
    // rememberSaveable — диалог не закроется сам при повороте экрана.
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = date,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.label_date)) },
            isError = isError,
            supportingText = { Text(stringResource(R.string.date_pick_hint)) },
            singleLine = true,
        )
        // Прозрачный слой поверх поля ловит нажатие (у readOnly-поля своего onClick нет).
        Box(Modifier.matchParentSize().clickable { showPicker = true })
    }

    if (showPicker) {
        val initialMillis = runCatching { dateFormat.parse(date)?.time }.getOrNull()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onDateChange(dateFormat.format(it)) }
                    showPicker = false
                }) { Text(stringResource(R.string.date_pick_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.date_pick_cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
