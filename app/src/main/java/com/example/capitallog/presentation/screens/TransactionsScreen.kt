package com.example.capitallog.presentation.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.capitallog.R
import com.example.capitallog.presentation.preview.sampleTransactions
import com.example.capitallog.domain.model.transactionCategories
import com.example.capitallog.domain.model.CategoryShare
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.presentation.components.ActionTile
import com.example.capitallog.presentation.components.CategoryChip
import com.example.capitallog.presentation.components.DarkPill
import com.example.capitallog.presentation.components.EmptyTransactions
import com.example.capitallog.presentation.components.LanguageSwitcher
import com.example.capitallog.presentation.components.Panel
import com.example.capitallog.presentation.components.SectionHeader
import com.example.capitallog.presentation.components.ThemeToggle
import com.example.capitallog.presentation.components.TransactionCard
import com.example.capitallog.presentation.components.categoryLabel
import com.example.capitallog.presentation.localization.AppLanguage
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.GradientInk
import com.example.capitallog.presentation.theme.HeaderGradient
import com.example.capitallog.presentation.theme.ReportColors
import com.example.capitallog.presentation.theme.Spacing
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private fun Modifier.sidePadding() = this.padding(horizontal = Spacing.medium)

@Composable
fun TransactionsScreen(
    // Все данные, необходимые для отображения экрана.
    uiState: TransactionsUiState,
    language: AppLanguage,
    isDarkTheme: Boolean,

    // Экран сообщает о действиях через функции.
    // Он не знает, как ViewModel обрабатывает эти действия.
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeToggle: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRetry: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onAddClick: (TransactionType) -> Unit,
    onInvestmentClick: () -> Unit,
    onRatesClick: () -> Unit = {},
    onSimulateError: (() -> Unit)? = null,
    onSignOut: () -> Unit = {},
    onDismissActionError: () -> Unit = {},
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Шапка рисуется под строкой состояния, поэтому системные отступы Scaffold отключены.
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(bottom = bottomInset + Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            item {
                HomeHeader(
                    balance = uiState.income - uiState.expenses,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    onSignOut = onSignOut,
                )
            }

            item {
                // Суммы уже рассчитаны во ViewModel.
                Panel(Modifier.sidePadding()) {
                    AmountRow(
                        label = stringResource(R.string.recent_income),
                        value = money(uiState.income),
                        valueColor = MaterialTheme.colorScheme.primary,
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                    AmountRow(
                        label = stringResource(R.string.recent_expenses),
                        value = money(uiState.expenses),
                        valueColor = MaterialTheme.colorScheme.error,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.sidePadding().fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                ) {
                    ActionTile(
                        smallLabel = stringResource(R.string.tile_add),
                        title = stringResource(R.string.tile_expense),
                        glyph = "−",
                        onClick = { onAddClick(TransactionType.Expense) },
                        modifier = Modifier.weight(1f).height(104.dp),
                    )
                    ActionTile(
                        smallLabel = stringResource(R.string.tile_add),
                        title = stringResource(R.string.tile_income),
                        glyph = "+",
                        onClick = { onAddClick(TransactionType.Income) },
                        modifier = Modifier.weight(1f).height(104.dp),
                    )
                    ActionTile(
                        smallLabel = stringResource(R.string.tile_open),
                        title = stringResource(R.string.tile_invest),
                        glyph = "%",
                        onClick = onInvestmentClick,
                        modifier = Modifier.weight(1f).height(104.dp),
                    )
                }
            }

            item {
                // Курсы валют: Retrofit + кэш в Room.
                ActionTile(
                    smallLabel = stringResource(R.string.tile_open),
                    title = stringResource(R.string.rates_title),
                    glyph = "₸",
                    onClick = onRatesClick,
                    modifier = Modifier.sidePadding().fillMaxWidth().height(80.dp),
                )
            }

            item {
                SpendingReport(
                    shares = uiState.categoryShares,
                    modifier = Modifier.sidePadding(),
                )
            }

            item {
                Box(Modifier.sidePadding()) {
                    SectionHeader(
                        title = stringResource(R.string.section_transactions),
                        trailingText = if (!uiState.isLoading && !uiState.hasError) {
                            stringResource(R.string.items_count, uiState.transactions.size)
                        } else {
                            null
                        },
                    )
                }
            }

            item {
                OutlinedTextField(
                    // Значение приходит из ViewModel.
                    value = uiState.searchQuery,

                    // Изменение текста отправляется во ViewModel.
                    onValueChange = onSearchChange,

                    label = { Text(stringResource(R.string.search_label)) },
                    singleLine = true,
                    modifier = Modifier.sidePadding().fillMaxWidth(),
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                ) {
                    items(transactionCategories, key = { it }) { category ->
                        CategoryChip(
                            label = categoryLabel(category),
                            selected = uiState.selectedCategory == category,

                            // Сообщаем, какую категорию выбрали.
                            onClick = { onCategorySelected(category) },
                        )
                    }
                }
            }

            // Firestore не принял запись (нет сети надолго, правила безопасности и т.п.).
            if (uiState.actionFailed) {
                item {
                    Row(
                        modifier = Modifier.sidePadding().fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.error_save_transaction),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onDismissActionError) {
                            Text(stringResource(R.string.done))
                        }
                    }
                }
            }

            // Только debug-сборка получает это действие от Route.
            if (onSimulateError != null) {
                item {
                    TextButton(
                        onClick = onSimulateError,
                        modifier = Modifier.sidePadding(),
                    ) {
                        Text(stringResource(R.string.debug_test_error))
                    }
                }
            }

            // Выбираем, какое состояние показать.
            // Здесь только отображение — список уже отфильтрован.
            when {
                uiState.isLoading -> item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(Spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.small),
                    ) {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.loading_transactions))
                    }
                }

                uiState.hasError -> item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(Spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.small),
                    ) {
                        Text(
                            text = stringResource(R.string.error_load_transactions),
                            color = MaterialTheme.colorScheme.error,
                        )
                        Button(onClick = onRetry) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                uiState.transactions.isEmpty() -> item {
                    EmptyTransactions()
                }

                else -> items(
                    items = uiState.transactions,
                    key = { it.id },
                ) { transaction ->
                    TransactionCard(
                        transaction = transaction,
                        onClick = { onTransactionClick(transaction.id) },
                        // animateItem: карточки плавно появляются, исчезают и сдвигаются.
                        modifier = Modifier.animateItem().sidePadding(),
                    )
                }
            }
        }
    }
}

// Градиентная шапка: переключатель языка, приветствие и баланс.
@Composable
private fun HomeHeader(
    balance: Double,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(HeaderGradient),
    ) {
        Column(
            modifier = Modifier.statusBarsPadding().padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LanguageSwitcher(selected = language, onSelect = onLanguageChange)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ThemeToggle(isDark = isDarkTheme, onToggle = onThemeToggle)
                    androidx.compose.material3.TextButton(onClick = onSignOut) {
                        Text(stringResource(R.string.sign_out), color = GradientInk)
                    }
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.welcome),
                    style = MaterialTheme.typography.headlineLarge,
                    color = GradientInk,
                )
                Text(
                    text = stringResource(R.string.welcome_brand),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = GradientInk,
                )
            }

            Panel {
                Text(
                    text = stringResource(R.string.available_balance),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = money(balance),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AmountRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
    }
}

// Отчёт: столбцы по категориям расходов и легенда под ними.
@Composable
private fun SpendingReport(shares: List<CategoryShare>, modifier: Modifier = Modifier) {
    // animateContentSize: панель плавно меняет высоту, когда появляются первые расходы.
    Panel(modifier.animateContentSize()) {
        Text(
            text = stringResource(R.string.report_title),
            style = MaterialTheme.typography.titleMedium,
        )
        if (shares.isEmpty()) {
            Text(
                text = stringResource(R.string.report_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                shares.forEachIndexed { index, share ->
                    // Столбец плавно растёт до новой доли после добавления или удаления операции.
                    val barHeight by animateFloatAsState(
                        targetValue = share.fraction.coerceIn(0.05f, 1f),
                        animationSpec = tween(durationMillis = 600),
                        label = "reportBar",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "${(share.fraction * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barHeight)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ReportColors[index % ReportColors.size]),
                            )
                        }
                    }
                }
                // Пустые слоты, чтобы столбцы не растягивались, если категорий меньше пяти.
                repeat(5 - shares.size) {
                    Spacer(Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(Spacing.small))

            shares.withIndex().toList().chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                ) {
                    rowItems.forEach { (index, share) ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(ReportColors[index % ReportColors.size]),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = categoryLabel(share.category),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Форматирование числа для показа.
// Это оформление текста, поэтому оно может оставаться в UI.
private fun money(amount: Double): String {
    val sign = if (amount < 0) "−" else ""
    return String.format(Locale.US, "%s$%,.2f", sign, abs(amount))
}

// Общая обёртка для Preview.
// Передаём пустые обработчики: в Preview действия не нужны.
@Composable
private fun TransactionsPreviewContent(state: TransactionsUiState) {
    CapitalLogTheme {
        TransactionsScreen(
            uiState = state,
            language = AppLanguage.English,
            isDarkTheme = true,
            onLanguageChange = {},
            onThemeToggle = {},
            onSearchChange = {},
            onCategorySelected = {},
            onRetry = {},
            onTransactionClick = {},
            onAddClick = {},
            onInvestmentClick = {},
        )
    }
}

private val previewShares = listOf(
    CategoryShare("Food", 0.40f),
    CategoryShare("Study", 0.35f),
    CategoryShare("Transport", 0.25f),
)

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() {
    TransactionsPreviewContent(state = TransactionsUiState(isLoading = true))
}

@Preview(showBackground = true)
@Composable
private fun ContentPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(
            transactions = sampleTransactions,
            income = 365.0,
            expenses = 166.89,
            categoryShares = previewShares,
            isLoading = false,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    TransactionsPreviewContent(state = TransactionsUiState(isLoading = false))
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    TransactionsPreviewContent(
        state = TransactionsUiState(isLoading = false, hasError = true),
    )
}
