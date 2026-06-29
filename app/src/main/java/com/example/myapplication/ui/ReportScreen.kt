package com.example.myapplication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.Categories
import com.example.myapplication.util.CurrencyUtils
import com.example.myapplication.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onNavigateToSummary: () -> Unit,
    viewModel: ReportViewModel = viewModel()
) {
    val overview by viewModel.overview.collectAsState()
    val reports by viewModel.categoryReports.collectAsState()
    val timePeriod by viewModel.timePeriod.collectAsState()
    val currency by viewModel.currency.collectAsState()

    var editingCategory by remember { mutableStateOf<CategoryReportInfo?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Reports", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = onNavigateToSummary) {
                Text("Monthly Summary")
                Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time Filter
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TimePeriod.entries.forEachIndexed { index, period ->
                SegmentedButton(
                    selected = timePeriod == period,
                    onClick = { viewModel.setTimePeriod(period) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = TimePeriod.entries.size)
                ) {
                    Text(period.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Spending Overview Card
        SpendingOverviewCard(overview, currency)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Category Budgets", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(reports) { report ->
                CategoryBudgetCard(
                    report = report,
                    currency = currency,
                    onEdit = { editingCategory = report }
                )
            }
        }
    }

    editingCategory?.let { report ->
        BudgetEditDialog(
            report = report,
            onDismiss = { editingCategory = null },
            onConfirm = { newLimit ->
                viewModel.updateBudget(report.category, newLimit)
                editingCategory = null
            }
        )
    }
}

@Composable
fun SpendingOverviewCard(overview: OverviewInfo, currency: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Spent", style = MaterialTheme.typography.labelMedium)
                    Text(
                        CurrencyUtils.formatAmount(overview.totalSpent, currency),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Budget", style = MaterialTheme.typography.labelMedium)
                    Text(CurrencyUtils.formatAmount(overview.totalBudget, currency))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { overview.percentage.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = getProgressColor(overview.percentage)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "${(overview.percentage * 100).toInt()}% Used",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun CategoryBudgetCard(report: CategoryReportInfo, currency: String, onEdit: () -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Categories.getIconForCategory(report.category),
                    null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(report.category, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Spent", style = MaterialTheme.typography.labelSmall)
                    Text(CurrencyUtils.formatAmount(report.spent, currency))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Remaining", style = MaterialTheme.typography.labelSmall)
                    val remaining = report.budget - report.spent
                    Text(
                        CurrencyUtils.formatAmount(remaining, currency),
                        color = if (remaining < 0) Color.Red else Color.Unspecified
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Limit", style = MaterialTheme.typography.labelSmall)
                    Text(CurrencyUtils.formatAmount(report.budget, currency))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { report.percentage.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = if (report.percentage > 1f) Color.Red else getProgressColor(report.percentage)
            )
            if (report.percentage > 1f) {
                Text(
                    "Over Budget!",
                    color = Color.Red,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun BudgetEditDialog(report: CategoryReportInfo, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf(report.budget.toInt().toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${report.category} Budget") },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Monthly Limit") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(amount.toDoubleOrNull() ?: 0.0) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun getProgressColor(percentage: Float): Color {
    return when {
        percentage < 0.7f -> Color(0xFF2E7D32) // Green
        percentage < 0.9f -> Color(0xFFFFA500) // Orange
        else -> Color.Red
    }
}
