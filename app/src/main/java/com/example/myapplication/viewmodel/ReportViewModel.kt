package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

enum class TimePeriod { DAILY, WEEKLY, MONTHLY }

data class CategoryReportInfo(
    val category: String,
    val spent: Double,
    val budget: Double,
    val percentage: Float
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    private val sessionManager = SessionManager(application)

    val currency: StateFlow<String> = sessionManager.currency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "VND")

    private val _timePeriod = MutableStateFlow(TimePeriod.MONTHLY)
    val timePeriod = _timePeriod.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
        viewModelScope.launch {
            repository.initializeDefaultBudgets()
        }
    }

    fun setTimePeriod(period: TimePeriod) {
        _timePeriod.value = period
    }

    val categoryReports: StateFlow<List<CategoryReportInfo>> = combine(
        repository.allTransactions,
        repository.allBudgets,
        _timePeriod
    ) { transactions, budgets, period ->
        val filtered = filterByPeriod(transactions, period)
        val spendingMap = filtered.filter { it.isExpense }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount } }

        budgets.map { b ->
            val spent = Math.abs(spendingMap[b.category] ?: 0.0)
            val periodBudget = adjustBudgetForPeriod(b.limitAmount, period)
            CategoryReportInfo(
                category = b.category,
                spent = spent,
                budget = periodBudget,
                percentage = if (periodBudget > 0) (spent / periodBudget).toFloat() else 0f
            )
        }.sortedByDescending { it.percentage }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overview: StateFlow<OverviewInfo> = categoryReports.map { reports ->
        val totalSpent = reports.sumOf { it.spent }
        val totalBudget = reports.sumOf { it.budget }
        OverviewInfo(
            totalBudget = totalBudget,
            totalSpent = totalSpent,
            remaining = totalBudget - totalSpent,
            percentage = if (totalBudget > 0) (totalSpent / totalBudget).toFloat() else 0f
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OverviewInfo())

    // Summary data for Monthly Summary Screen
    val monthlySummary = repository.allTransactions.map { transactions ->
        val now = Calendar.getInstance()
        val currentMonth = now.get(Calendar.MONTH)
        val currentYear = now.get(Calendar.YEAR)
        
        val monthTransactions = transactions.filter {
            val cal = Calendar.getInstance().apply { timeInMillis = it.date }
            cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
        }

        val income = monthTransactions.filter { !it.isExpense }.sumOf { it.amount }
        val expense = Math.abs(monthTransactions.filter { it.isExpense }.sumOf { it.amount })
        
        val topCategories = monthTransactions.filter { it.isExpense }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { t -> Math.abs(t.amount) } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)

        SummaryData(
            totalIncome = income,
            totalExpense = expense,
            netSavings = income - expense,
            topCategories = topCategories,
            incomeCount = monthTransactions.count { !it.isExpense },
            expenseCount = monthTransactions.count { it.isExpense },
            maxExpense = monthTransactions.filter { it.isExpense }.maxOfOrNull { Math.abs(it.amount) } ?: 0.0,
            maxIncome = monthTransactions.filter { !it.isExpense }.maxOfOrNull { it.amount } ?: 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SummaryData())

    fun updateBudget(category: String, amount: Double) {
        viewModelScope.launch {
            repository.updateBudget(Budget(category, amount))
        }
    }

    private fun filterByPeriod(transactions: List<Transaction>, period: TimePeriod): List<Transaction> {
        val cal = Calendar.getInstance()
        val now = cal.timeInMillis
        return transactions.filter {
            when (period) {
                TimePeriod.DAILY -> isSameDay(it.date, now)
                TimePeriod.WEEKLY -> isSameWeek(it.date, now)
                TimePeriod.MONTHLY -> isSameMonth(it.date, now)
            }
        }
    }

    private fun adjustBudgetForPeriod(monthlyBudget: Double, period: TimePeriod): Double {
        return when (period) {
            TimePeriod.DAILY -> monthlyBudget / 30.0
            TimePeriod.WEEKLY -> monthlyBudget / 4.0
            TimePeriod.MONTHLY -> monthlyBudget
        }
    }

    private fun isSameDay(d1: Long, d2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = d1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = d2 }
        return c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR) && c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
    }

    private fun isSameWeek(d1: Long, d2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = d1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = d2 }
        return c1.get(Calendar.WEEK_OF_YEAR) == c2.get(Calendar.WEEK_OF_YEAR) && c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
    }

    private fun isSameMonth(d1: Long, d2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = d1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = d2 }
        return c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH) && c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
    }
}

data class OverviewInfo(
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val remaining: Double = 0.0,
    val percentage: Float = 0f
)

data class SummaryData(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netSavings: Double = 0.0,
    val topCategories: List<Pair<String, Double>> = emptyList(),
    val incomeCount: Int = 0,
    val expenseCount: Int = 0,
    val maxExpense: Double = 0.0,
    val maxIncome: Double = 0.0
)
