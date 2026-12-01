package com.example.capitallog.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.R
import com.example.capitallog.presentation.components.FinTopBar
import com.example.capitallog.presentation.components.SectionHeader
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.GradientInk
import com.example.capitallog.presentation.theme.HeaderGradient
import com.example.capitallog.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import com.example.capitallog.domain.analytics.AnalyticsScreens
import com.example.capitallog.domain.analytics.AnalyticsTracker
import java.util.Locale

// Route связывает ViewModel и экран; экран получает только состояние и события.
@Composable
fun InvestmentCalculatorRoute(
    onBack: () -> Unit,
    reminderViewModelStoreOwner: ViewModelStoreOwner,
    viewModel: InvestmentCalculatorViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val analytics: AnalyticsTracker = koinInject()
    LaunchedEffect(Unit) { analytics.logScreenView(AnalyticsScreens.InvestmentCalculator) }
    InvestmentCalculatorScreen(state, viewModel::onMonthlyChange,
        viewModel::onInterestChange, viewModel::onYearsChange,
        viewModel::onCalculate, onBack,
        reminder = { InvestmentReminderRoute(reminderViewModelStoreOwner) })
}

@Composable
fun InvestmentCalculatorScreen(
    uiState: InvestmentUiState,
    onMonthlyChange: (String) -> Unit,
    onInterestChange: (String) -> Unit,
    onYearsChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onBack: () -> Unit,
    // Слот для напоминания: превью экрана работают без Android-уведомлений.
    reminder: @Composable () -> Unit = {},
) {
    Scaffold(
        topBar = { FinTopBar(title = stringResource(R.string.calc_title), onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Text(
                stringResource(R.string.calc_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = uiState.monthlyDeposit,
                onValueChange = onMonthlyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.calc_monthly)) },
                prefix = { Text("$") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                OutlinedTextField(
                    value = uiState.annualInterest,
                    onValueChange = onInterestChange,
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.calc_interest)) },
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = uiState.years,
                    onValueChange = onYearsChange,
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.calc_years)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
            Button(
                onClick = onCalculate,
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
            ) {
                Text(stringResource(R.string.calc_button))
            }
            uiState.error?.let { error ->
                Text(
                    text = stringResource(
                        when (error) {
                            InvestmentError.InvalidInput -> R.string.calc_error_input
                            InvestmentError.OutOfRange -> R.string.calc_error_range
                        },
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Spacing.panel))
                    .background(HeaderGradient)
                    .padding(Spacing.medium),
            ) {
                Text(
                    stringResource(R.string.calc_future),
                    style = MaterialTheme.typography.labelSmall,
                    color = GradientInk,
                )
                Text(
                    uiState.result?.let { String.format(Locale.US, "$%,.0f", it) } ?: "—",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GradientInk,
                )
            }
            // Напоминание сразу под результатом, чтобы его не нужно было искать.
            reminder()
            SectionHeader(
                stringResource(R.string.calc_projected),
                stringResource(R.string.calc_portfolio),
            )
            GrowthChart(uiState.growth)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Text(
                    stringResource(R.string.calc_tip),
                    modifier = Modifier.padding(Spacing.medium),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(Spacing.extraSmall))
            Text(
                stringResource(R.string.calc_disclaimer),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GrowthChart(points: List<Float>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    // Canvas uses the available width, so the chart adapts to different screens.
    Canvas(modifier = Modifier.fillMaxWidth().height(Spacing.chartHeight)) {
        repeat(4) { index ->
            val y = size.height * index / 3f
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y))
        }
        if (points.size < 2) return@Canvas
        val path = Path().apply {
            points.forEachIndexed { index, value ->
                val x = size.width * index / (points.size - 1)
                val y = size.height * (1f - value)
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        drawPath(path, lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f))
    }
}

@Preview(showBackground = true)
@Composable
private fun InvestmentCalculatorScreenPreview() {
    CapitalLogTheme { InvestmentCalculatorScreen(InvestmentUiState(result = 24581.0), {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun GrowthChartPreview() {
    CapitalLogTheme { GrowthChart(listOf(0f, 0.2f, 0.5f, 1f)) }
}
