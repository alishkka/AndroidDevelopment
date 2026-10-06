package com.example.capitallog.ui.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import kotlin.math.pow

@Composable
fun InvestmentCalculatorScreen(onBack: () -> Unit) {
    // Inputs and the calculated result survive normal recompositions.
    var monthlyDeposit by remember { mutableStateOf("150") }
    var annualInterest by remember { mutableStateOf("6") }
    var years by remember { mutableStateOf("10") }
    var result by remember { mutableStateOf(calculateInvestment(150.0, 6.0, 10)) }

    Scaffold(
        topBar = { FinTopBar(title = "Investment calculator", onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Text(
                "Explore how consistent monthly investing may grow over time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = monthlyDeposit,
                onValueChange = { monthlyDeposit = it },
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
                    value = annualInterest,
                    onValueChange = { annualInterest = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Interest") },
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = years,
                    onValueChange = { years = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Years") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
            Button(
                onClick = {
                    result = calculateInvestment(
                        monthlyDeposit.toDoubleOrNull() ?: 0.0,
                        annualInterest.toDoubleOrNull() ?: 0.0,
                        years.toIntOrNull() ?: 0,
                    )
                },
                modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
            ) {
                Text("Calculate")
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(Spacing.medium)) {
                    Text("FUTURE AMOUNT", style = MaterialTheme.typography.labelSmall)
                    Text(
                        String.format(Locale.US, "$%,.0f", result),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            SectionHeader("Projected growth", "Portfolio value")
            GrowthChart()
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(
                    "Tip: Automating deposits can make consistency easier - even when markets move.",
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
private fun GrowthChart() {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    // Canvas uses the available width, so the chart adapts to different screens.
    Canvas(modifier = Modifier.fillMaxWidth().height(Spacing.chartHeight)) {
        repeat(4) { index ->
            val y = size.height * index / 3f
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y))
        }
        val path = Path().apply {
            moveTo(0f, size.height)
            cubicTo(
                size.width * 0.25f,
                size.height * 0.95f,
                size.width * 0.55f,
                size.height * 0.45f,
                size.width,
                size.height * 0.08f,
            )
        }
        drawPath(path, lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f))
    }
}

private fun calculateInvestment(monthly: Double, annualPercent: Double, years: Int): Double {
    val months = years.coerceAtLeast(0) * 12
    if (months == 0) return 0.0
    val monthlyRate = annualPercent.coerceAtLeast(0.0) / 100.0 / 12.0
    // Future value of equal monthly deposits; zero interest is handled separately.
    return if (monthlyRate == 0.0) {
        monthly * months
    } else {
        monthly * ((1.0 + monthlyRate).pow(months) - 1.0) / monthlyRate
    }
}

@Preview(showBackground = true)
@Composable
private fun InvestmentCalculatorScreenPreview() {
    CapitalLogTheme { InvestmentCalculatorScreen {} }
}

@Preview(showBackground = true)
@Composable
private fun GrowthChartPreview() {
    CapitalLogTheme { GrowthChart() }
}
