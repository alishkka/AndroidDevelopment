package com.example.capitallog.presentation.rates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.R
import com.example.capitallog.domain.analytics.AnalyticsScreens
import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.presentation.components.FinTopBar
import com.example.capitallog.presentation.components.Panel
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.text.DateFormat
import java.util.Date
import java.util.Locale

// Route: берёт состояние из ViewModel и передаёт экрану вместе с событиями.
@Composable
fun ExchangeRatesRoute(
    onBack: () -> Unit,
    viewModel: ExchangeRatesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val analytics: AnalyticsTracker = koinInject()
    LaunchedEffect(Unit) { analytics.logScreenView(AnalyticsScreens.ExchangeRates) }

    ExchangeRatesScreen(uiState = state, onRetry = viewModel::onRetry, onBack = onBack)
}

@Composable
fun ExchangeRatesScreen(
    uiState: ExchangeRatesUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            FinTopBar(
                title = stringResource(R.string.rates_title),
                onBack = onBack,
                actionLabel = stringResource(R.string.rates_refresh),
                onAction = onRetry,
            )
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)
        when (uiState) {
            ExchangeRatesUiState.Loading -> CenteredMessage(modifier) {
                CircularProgressIndicator()
                Text(stringResource(R.string.rates_loading))
            }

            ExchangeRatesUiState.Error -> CenteredMessage(modifier) {
                Text(
                    stringResource(R.string.rates_error),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }

            ExchangeRatesUiState.Empty -> CenteredMessage(modifier) {
                Image(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(Spacing.touchTarget),
                )
                Text(stringResource(R.string.rates_empty_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.rates_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            is ExchangeRatesUiState.Content -> RatesList(uiState, onRetry, modifier)
        }
    }
}

@Composable
private fun RatesList(
    state: ExchangeRatesUiState.Content,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val updatedAt = remember(state.updatedAtMillis) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(state.updatedAtMillis))
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        item(key = "status") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                // Плашка «нет сети» плавно появляется и исчезает.
                AnimatedVisibility(visible = state.isOffline) {
                    OfflineBanner(updatedAt = updatedAt, onRetry = onRetry)
                }
                AnimatedVisibility(visible = state.isRefreshing) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                Text(
                    stringResource(R.string.rates_updated, updatedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(items = state.rates, key = { it.currency }) { rate ->
            RateRow(rate)
        }
    }
}

@Composable
private fun OfflineBanner(updatedAt: String, onRetry: () -> Unit) {
    Panel {
        Text(
            stringResource(R.string.rates_offline, updatedAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
private fun RateRow(rate: ExchangeRate) {
    Panel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.rates_per_unit, rate.currency),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                formatTenge(rate.rateInTenge),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

// У «дешёвых» валют (KGS, UZS) курс меньше 1 ₸ — показываем больше знаков.
private fun formatTenge(value: Double): String =
    String.format(Locale.US, if (value < 1.0) "%,.4f ₸" else "%,.2f ₸", value)

@Composable
private fun CenteredMessage(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.padding(Spacing.large), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
        ) { content() }
    }
}

private val previewRates = listOf(
    ExchangeRate("USD", 519.84, 0L),
    ExchangeRate("EUR", 561.20, 0L),
    ExchangeRate("UZS", 0.0412, 0L),
)

@Preview(showBackground = true)
@Composable
private fun ExchangeRatesContentPreview() {
    CapitalLogTheme {
        ExchangeRatesScreen(
            ExchangeRatesUiState.Content(previewRates, 0L, isRefreshing = false, isOffline = true),
            onRetry = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExchangeRatesErrorPreview() {
    CapitalLogTheme { ExchangeRatesScreen(ExchangeRatesUiState.Error, onRetry = {}, onBack = {}) }
}
