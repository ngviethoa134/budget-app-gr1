package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val totalExpenses: Flow<Double?> = transactionDao.getTotalExpenses()
    val totalIncome: Flow<Double?> = transactionDao.getTotalIncome()

    suspend fun insert(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun delete(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    fun getFilteredTransactions(
        searchQuery: String,
        category: String?,
        isExpense: Boolean?,
        startDate: Long,
        endDate: Long,
        sortBy: String
    ): Flow<List<Transaction>> {
        return transactionDao.getFilteredTransactions(
            searchQuery = searchQuery,
            category = category,
            isExpense = isExpense,
            startDate = startDate,
            endDate = endDate,
            sortBy = sortBy
        )
    }

    fun getSpendingByCategory(): Flow<List<CategorySpending>> {
        return transactionDao.getSpendingByCategory()
    }

    // Budget methods
    val allBudgets: Flow<List<Budget>> = transactionDao.getAllBudgets()

    suspend fun updateBudget(budget: Budget) {
        transactionDao.insertBudget(budget)
    }

    suspend fun initializeDefaultBudgets() {
        if (transactionDao.getBudgetCount() == 0) {
            val defaults = listOf(
                Budget("Food", 5000000.0),
                Budget("Transport", 2000000.0),
                Budget("Shopping", 3000000.0),
                Budget("Bills", 4000000.0),
                Budget("Entertainment", 2000000.0),
                Budget("Health", 2000000.0),
                Budget("Education", 3000000.0),
                Budget("Other", 2000000.0)
            )
            defaults.forEach { transactionDao.insertBudget(it) }
        }
    }
}
