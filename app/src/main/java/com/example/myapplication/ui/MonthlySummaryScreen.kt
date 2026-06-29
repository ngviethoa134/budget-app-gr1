package com.example.myapplication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.util.CurrencyUtils
import com.example.myapplication.viewmodel.ReportViewModel
import com.example.myapplication.viewmodel.SummaryData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlySummaryScreen(
    onBack: () -> Unit,
    viewModel: ReportViewModel = viewModel()
) {
    val summary by viewModel.monthlySummary.collectAsState()
    val currency by viewModel.currency.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Financial Summary Section
            item {
                Text("Financial Summary", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SummaryRow("Total Income", summary.totalIncome, Icons.Default.TrendingUp, Color(0xFF2E7D32), currency)
                        SummaryRow("Total Expense", summary.totalExpense, Icons.Default.TrendingDown, Color.Red, currency)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow("Net Savings", summary.netSavings, Icons.Default.Info, MaterialTheme.colorScheme.primary, currency)
                    }
                }
            }

            // Top Spending Categories
            item {
                Text("Top Spending Categories", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        summary.topCategories.forEach { (category, amount) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(category)
                                Text(
                                    CurrencyUtils.formatAmount(amount, currency),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Monthly Statistics
            item {
                Text("Monthly Statistics", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatRow("Income Trans.", summary.incomeCount.toString())
                        StatRow("Expense Trans.", summary.expenseCount.toString())
                        StatRow("Largest Expense", CurrencyUtils.formatAmount(summary.maxExpense, currency))
                        StatRow("Largest Income", CurrencyUtils.formatAmount(summary.maxIncome, currency))
                    }
                }
            }

            // Spending Advice
            item {
                Text("Spending Advice", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        getAdvice(summary).forEach { advice ->
                            Text("• $advice", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, amount: Double, icon: ImageVector, color: Color, currency: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, modifier = Modifier.weight(1f))
        Text(CurrencyUtils.formatAmount(amount, currency), color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

fun getAdvice(summary: SummaryData): List<String> {
    val advice = mutableListOf<String>()
    if (summary.totalExpense > summary.totalIncome && summary.totalIncome > 0) {
        advice.add("Your expenses exceed your income. Consider reviewing non-essential spending.")
    }
    if (summary.netSavings > 0) {
        val percent = if (summary.totalIncome > 0) (summary.netSavings / summary.totalIncome * 100).toInt() else 0
        advice.add("Great! You saved $percent% of your income this month.")
    }
    summary.topCategories.firstOrNull()?.let {
        advice.add("Your highest expense is ${it.first}. Try to set a strict limit for this category.")
    }
    return advice.ifEmpty { listOf("Start tracking transactions to get personalized advice!") }
}
