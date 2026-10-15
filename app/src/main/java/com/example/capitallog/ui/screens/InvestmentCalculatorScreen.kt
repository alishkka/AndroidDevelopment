package com.example.capitallog.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.capitallog.ui.components.FinTopBar
import com.example.capitallog.ui.components.SectionHeader
import com.example.capitallog.ui.theme.CapitalLogTheme
import com.example.capitallog.ui.theme.Spacing
import java.util.Locale

// Route связывает ViewModel и экран; экран получает только состояние и события.
@Composable
fun InvestmentCalculatorRoute(onBack: () -> Unit) {
    val viewModel: InvestmentCalculatorViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InvestmentCalculatorScreen(state, viewModel::onMonthlyChange,
        viewModel::onInterestChange, viewModel::onYearsChange,
        viewModel::onCalculate, onBack)
}

@Composable
fun InvestmentCalculatorScreen(
    uiState: InvestmentUiState,
    onMonthlyChange: (String) -> Unit,
    onInterestChange: (String) -> Unit,
    onYearsChange: (String) -> Unit,
    onCalculate: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { FinTopBar(title = "Investment calculator", onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Text(
                "Explore how consistent monthly investing may grow over time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = uiState.monthlyDeposit,
                onValueChange = onMonthlyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Monthly deposit") },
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
                    label = { Text("Interest") },
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = uiState.years,
                    onValueChange = onYearsChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Years") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
            Button(
                onClick = onCalculate,
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
            ) {
                Text("Calculate")
            }
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(Spacing.medium)) {
                    Text("FUTURE AMOUNT", style = MaterialTheme.typography.labelSmall)
                    Text(
                        uiState.result?.let { String.format(Locale.US, "$%,.0f", it) } ?: "—",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            SectionHeader("Projected growth", "Portfolio value")
            GrowthChart(uiState.growth)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(
                    uiState.tip,
                    modifier = Modifier.padding(Spacing.medium),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(Spacing.extraSmall))
            Text(
                "For educational purposes only",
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
