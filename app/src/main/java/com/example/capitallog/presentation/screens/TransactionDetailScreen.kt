package com.example.capitallog.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.R
import com.example.capitallog.presentation.preview.sampleTransactions
import com.example.capitallog.domain.analytics.AnalyticsScreens
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.Transaction
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import com.example.capitallog.presentation.components.FinTopBar
import com.example.capitallog.presentation.components.Panel
import com.example.capitallog.presentation.components.SectionHeader
import com.example.capitallog.presentation.components.amountColor
import com.example.capitallog.presentation.components.categoryLabel
import com.example.capitallog.presentation.components.transactionTitle
import com.example.capitallog.presentation.components.formattedAmount
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.Spacing

// Удаление идёт через TransactionsViewModel (onDelete): её scope живёт дольше экрана,
// поэтому запись в Firestore не отменится, когда мы сразу уйдём назад.
@Composable
fun TransactionDetailRoute(
    transactionId: String,
    onBack: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    viewModel: TransactionDetailViewModel = koinViewModel(parameters = { parametersOf(transactionId) }),
) {
    val analytics: AnalyticsTracker = koinInject()
    LaunchedEffect(Unit) { analytics.logScreenView(AnalyticsScreens.TransactionDetail) }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TransactionDetailScreen(state, onBack, onEdit, onDelete)
}

@Composable
fun TransactionDetailScreen(
    uiState: TransactionDetailUiState,
    onBack: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit = {},
) {
    val transaction = uiState.transaction
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    if (confirmDelete && transaction != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete(transaction)
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.reminder_stop))
                }
            },
        )
    }
    Scaffold(
        topBar = { FinTopBar(title = stringResource(R.string.detail_title), onBack = onBack) },
    ) { innerPadding ->
        if (uiState.isLoading || uiState.hasError || transaction == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (uiState.isLoading) CircularProgressIndicator()
                Text(
                    text = when {
                        uiState.isLoading -> stringResource(R.string.detail_loading)
                        uiState.hasError -> stringResource(R.string.error_load_transactions)
                        else -> stringResource(R.string.detail_not_found)
                    },
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(Spacing.medium))
                Button(onClick = onBack) { Text(stringResource(R.string.detail_back)) }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
                    .verticalScroll(rememberScrollState()).padding(Spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(transaction.amountColor().copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_wallet),
                        contentDescription = stringResource(R.string.cd_wallet_for, transactionTitle(transaction)),
                        colorFilter = ColorFilter.tint(transaction.amountColor()),
                        modifier = Modifier.size(Spacing.large + Spacing.small),
                    )
                }
                Spacer(Modifier.height(Spacing.small))
                Text(
                    transactionTitle(transaction),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    transaction.formattedAmount(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = transaction.amountColor(),
                )
                Text(
                    "${categoryLabel(transaction.category)} · ID ${transaction.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Spacing.large))
                Box(Modifier.fillMaxWidth()) {
                    SectionHeader(stringResource(R.string.detail_info))
                }
                Spacer(Modifier.height(Spacing.small))
                Panel {
                    DetailRow(stringResource(R.string.label_category), categoryLabel(transaction.category))
                    DetailRow(stringResource(R.string.label_date), transaction.date)
                    DetailRow(stringResource(R.string.label_note), transaction.note)
                }
                Spacer(Modifier.height(Spacing.large))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                ) {
                    OutlinedButton(onClick = { onEdit(transaction) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.edit))
                    }
                    Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.done))
                    }
                }
                Spacer(Modifier.height(Spacing.small))
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label,
            modifier = Modifier.weight(0.35f),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            modifier = Modifier.weight(0.65f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionDetailScreenPreview() {
    CapitalLogTheme { TransactionDetailScreen(TransactionDetailUiState(sampleTransactions[1]), {}, {}) }
}
