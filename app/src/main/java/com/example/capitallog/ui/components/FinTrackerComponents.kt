package com.example.capitallog.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.R
import com.example.capitallog.data.sampleTransactions
import com.example.capitallog.model.Transaction
import com.example.capitallog.model.TransactionType
import com.example.capitallog.ui.theme.CapitalLogTheme
import com.example.capitallog.ui.theme.Spacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    // Shared top bar keeps titles, back navigation, and actions consistent.
    TopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(Spacing.touchTarget)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "‹", style = MaterialTheme.typography.headlineMedium)
                }
            }
        },
        actions = {
            if (actionLabel != null && onAction != null) {
                Box(
                    modifier = Modifier
                        .height(Spacing.touchTarget)
                        .clickable(onClick = onAction)
                        .padding(horizontal = Spacing.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(actionLabel, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
    )
}

@Composable
fun SectionHeader(title: String, trailingText: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (trailingText != null) {
            Text(
                trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        modifier = Modifier.heightIn(min = Spacing.touchTarget),
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        leadingIcon = if (selected) ({ Text("✓") }) else null,
    )
}

@Composable
fun TransactionCard(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The card is reusable because its content and click action arrive as parameters.
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Spacing.touchTarget)
                    .clip(RoundedCornerShape(Spacing.small)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = "Wallet icon for ${transaction.title}",
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(Spacing.large),
                )
            }
            Spacer(Modifier.width(Spacing.small))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${transaction.category} · ${transaction.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(Spacing.small))
            Text(
                text = transaction.formattedAmount(),
                color = transaction.amountColor(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun EmptyTransactions(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_wallet),
            contentDescription = "Empty wallet",
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(Spacing.touchTarget),
        )
        Spacer(Modifier.height(Spacing.small))
        Text("No transactions yet", style = MaterialTheme.typography.titleMedium)
        Text(
            "Add your first entry to start tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun Transaction.formattedAmount(): String {
    val sign = if (type == TransactionType.Income) "+" else "−"
    return String.format(Locale.US, "%s$%,.2f", sign, amount)
}

@Composable
fun Transaction.amountColor(): Color =
    if (type == TransactionType.Income) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.error

@Preview(showBackground = true)
@Composable
private fun TransactionCardPreview() {
    CapitalLogTheme { TransactionCard(sampleTransactions.first(), {}) }
}

@Preview(showBackground = true)
@Composable
private fun CategoryChipPreview() {
    CapitalLogTheme { CategoryChip("Food", true, {}) }
}

@Preview(showBackground = true)
@Composable
private fun SectionHeaderPreview() {
    CapitalLogTheme { SectionHeader("Recent activity", "10 items") }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyTransactionsDarkPreview() {
    CapitalLogTheme { EmptyTransactions() }
}

@Preview(showBackground = true)
@Composable
private fun FinTopBarPreview() {
    CapitalLogTheme { FinTopBar("Transaction details", onBack = {}) }
}
