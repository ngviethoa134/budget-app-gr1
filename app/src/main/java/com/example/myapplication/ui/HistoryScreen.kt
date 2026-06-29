package com.example.myapplication.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.Categories
import com.example.myapplication.data.Transaction
import com.example.myapplication.ui.components.TransactionEditDialog
import com.example.myapplication.ui.components.TransactionItem
import com.example.myapplication.util.CurrencyUtils
import com.example.myapplication.viewmodel.BudgetViewModel
import com.example.myapplication.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    historyViewModel: HistoryViewModel = viewModel(),
    budgetViewModel: BudgetViewModel = viewModel()
) {
    val uiState by historyViewModel.uiState.collectAsState()
    val transactions by historyViewModel.transactionList.collectAsState()
    val currency by historyViewModel.currency.collectAsState()
    
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showSortPicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { historyViewModel.updateSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search transaction name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { historyViewModel.updateSearch("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        // Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Date Range Chip
            FilterChip(
                selected = uiState.startDate != 0L || uiState.endDate != Long.MAX_VALUE,
                onClick = { showDateRangePicker = true },
                label = {
                    val label = if (uiState.startDate == 0L && uiState.endDate == Long.MAX_VALUE) {
                        "Date Range"
                    } else {
                        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                        "${sdf.format(Date(uiState.startDate))} - ${sdf.format(Date(uiState.endDate))}"
                    }
                    Text(label)
                },
                trailingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(18.dp)) }
            )

            // Category Chip
            FilterChip(
                selected = uiState.selectedCategory != null,
                onClick = { showCategoryPicker = true },
                label = { Text(uiState.selectedCategory ?: "Category") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
            )

            // Sort Chip
            FilterChip(
                selected = uiState.sortBy != "DATE_DESC",
                onClick = { showSortPicker = true },
                label = {
                    val label = when (uiState.sortBy) {
                        "DATE_DESC" -> "Newest"
                        "DATE_ASC" -> "Oldest"
                        "AMOUNT_DESC" -> "Highest"
                        "AMOUNT_ASC" -> "Lowest"
                        else -> "Sort"
                    }
                    Text(label)
                },
                trailingIcon = { Icon(Icons.Default.Sort, null, Modifier.size(18.dp)) }
            )
        }

        if (transactions.isEmpty()) {
            EmptyHistoryState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(transactions, key = { it.id }) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        currency = currency,
                        onDelete = { budgetViewModel.deleteTransaction(transaction) },
                        onEdit = { editingTransaction = transaction }
                    )
                }
            }
        }
    }

    // Edit Dialog
    editingTransaction?.let { transaction ->
        TransactionEditDialog(
            transaction = transaction,
            onDismiss = { editingTransaction = null },
            onConfirm = { title, amount, category, isExpense ->
                budgetViewModel.updateTransaction(transaction.copy(
                    title = title,
                    amount = amount,
                    category = category,
                    isExpense = isExpense
                ))
                editingTransaction = null
            }
        )
    }

    // Date Range Picker Dialog
    if (showDateRangePicker) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = if (uiState.startDate != 0L) uiState.startDate else null,
            initialSelectedEndDateMillis = if (uiState.endDate != Long.MAX_VALUE) uiState.endDate else null
        )

        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    historyViewModel.updateDateRange(
                        dateRangePickerState.selectedStartDateMillis,
                        dateRangePickerState.selectedEndDateMillis
                    )
                    showDateRangePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = {
                    historyViewModel.updateDateRange(null, null)
                    showDateRangePicker = false
                }) { Text("Clear") }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Category Picker Bottom Sheet
    if (showCategoryPicker) {
        ModalBottomSheet(onDismissRequest = { showCategoryPicker = false }) {
            val categories = listOf("All Categories", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Salary", "Bonus", "Business", "Investment", "Gift", "Freelance", "Refund", "Other")
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text("Select Category", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    items(categories) { cat ->
                        ListItem(
                            headlineContent = { Text(cat) },
                            modifier = Modifier.clickable {
                                historyViewModel.updateCategory(if (cat == "All Categories") null else cat)
                                showCategoryPicker = false
                            },
                            trailingContent = {
                                if ((uiState.selectedCategory ?: "All Categories") == cat) {
                                    Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Sort Picker Bottom Sheet
    if (showSortPicker) {
        ModalBottomSheet(onDismissRequest = { showSortPicker = false }) {
            val options = listOf(
                "DATE_DESC" to "Newest First",
                "DATE_ASC" to "Oldest First",
                "AMOUNT_DESC" to "Highest Amount",
                "AMOUNT_ASC" to "Lowest Amount"
            )
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text("Sort By", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                options.forEach { (value, label) ->
                    ListItem(
                        headlineContent = { Text(label) },
                        modifier = Modifier.clickable {
                            historyViewModel.updateSort(value)
                            showSortPicker = false
                        },
                        trailingContent = {
                            if (uiState.sortBy == value) {
                                Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyHistoryState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No transactions found.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Try changing your search or filters.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center
        )
    }
}
