package com.example.capitallog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.R
import com.example.capitallog.data.sampleTransactions
import com.example.capitallog.model.Transaction
import com.example.capitallog.ui.components.FinTopBar
import com.example.capitallog.ui.components.SectionHeader
import com.example.capitallog.ui.components.amountColor
import com.example.capitallog.ui.components.formattedAmount
import com.example.capitallog.ui.theme.CapitalLogTheme
import com.example.capitallog.ui.theme.Spacing

data class TransactionDetailUiState(
    val transaction: Transaction? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@Composable
fun TransactionDetailRoute(
    viewModel: TransactionsViewModel,
    transactionId: String?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    // remember хранит подписку, а не данные приложения.
    val detailFlow = remember(viewModel, transactionId) {
        viewModel.observeTransaction(transactionId)
    }
    val state by detailFlow.collectAsStateWithLifecycle(
        initialValue = TransactionDetailUiState(isLoading = true),
    )
    TransactionDetailScreen(state, onBack, onEdit)
}

@Composable
fun TransactionDetailScreen(
    uiState: TransactionDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val transaction = uiState.transaction
    Scaffold(
        topBar = { FinTopBar(title = "Transaction details", onBack = onBack) },
    ) { innerPadding ->
        if (uiState.isLoading || uiState.error != null || transaction == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (uiState.isLoading) CircularProgressIndicator()
                Text(
                    if (uiState.isLoading) "Loading transaction…"
                    else uiState.error ?: "Transaction not found",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(Spacing.medium))
                Button(onClick = onBack) { Text("Back to transactions") }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
                    .verticalScroll(rememberScrollState()).padding(Spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = "Wallet for transaction ${transaction.title}",
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(Spacing.touchTarget),
                )
                Text(
                    transaction.formattedAmount(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = transaction.amountColor(),
                )
                Text(
                    "${transaction.category} · ID ${transaction.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Spacing.large))
                SectionHeader("Information")
                Spacer(Modifier.height(Spacing.small))
                Card(modifier = Modifier.fillMaxWidth()) {
                    DetailRow("Category", transaction.category)
                    DetailRow("Date", transaction.date)
                    DetailRow("Note", transaction.note)
                }
                Spacer(Modifier.height(Spacing.large))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                ) {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Edit")
                    }
                    Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(Spacing.medium),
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
