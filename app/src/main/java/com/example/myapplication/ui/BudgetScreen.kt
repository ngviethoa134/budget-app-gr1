package com.example.myapplication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.Transaction
import com.example.myapplication.ui.components.TransactionEditDialog
import com.example.myapplication.ui.components.TransactionItem
import com.example.myapplication.util.CurrencyUtils
import com.example.myapplication.viewmodel.BudgetViewModel

@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel = viewModel(),
    showAddDialog: Boolean,
    onDismissDialog: () -> Unit
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpenses by viewModel.totalExpenses.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val displayName by viewModel.displayName.collectAsState()
    val balance = totalIncome - totalExpenses

    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Hello, $displayName!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        BalanceCard(balance, totalIncome, totalExpenses, currency)
        
        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(transactions, key = { it.id }) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    currency = currency,
                    onDelete = { viewModel.deleteTransaction(transaction) },
                    onEdit = { editingTransaction = transaction }
                )
            }
        }
    }

    if (showAddDialog) {
        TransactionEditDialog(
            onDismiss = onDismissDialog,
            onConfirm = { title, amount, category, isExpense ->
                viewModel.addTransaction(title, amount, category, isExpense)
                onDismissDialog()
            }
        )
    }

    editingTransaction?.let { transaction ->
        TransactionEditDialog(
            transaction = transaction,
            onDismiss = { editingTransaction = null },
            onConfirm = { title, amount, category, isExpense ->
                viewModel.updateTransaction(transaction.copy(
                    title = title,
                    amount = amount,
                    category = category,
                    isExpense = isExpense
                ))
                editingTransaction = null
            }
        )
    }
}

@Composable
fun BalanceCard(balance: Double, income: Double, expenses: Double, currency: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Balance", style = MaterialTheme.typography.labelLarge)
            Text(
                text = CurrencyUtils.formatAmount(balance, currency),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (balance >= 0) Color(0xFF2E7D32) else Color.Red
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem("Income", income, Color(0xFF2E7D32), currency)
                SummaryItem("Expenses", expenses, Color.Red, currency)
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, amount: Double, color: Color, currency: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = CurrencyUtils.formatAmount(amount, currency),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
