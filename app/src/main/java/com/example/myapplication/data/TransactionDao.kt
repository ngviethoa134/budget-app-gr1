package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT SUM(amount) FROM transactions WHERE isExpense = 1")
    fun getTotalExpenses(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE isExpense = 0")
    fun getTotalIncome(): Flow<Double?>

    // History filtering
    @Query("""
        SELECT * FROM transactions 
        WHERE (title LIKE '%' || :searchQuery || '%')
        AND (:category IS NULL OR category = :category)
        AND (:isExpense IS NULL OR isExpense = :isExpense)
        AND (date >= :startDate AND date <= :endDate)
        ORDER BY 
            CASE WHEN :sortBy = 'DATE_DESC' THEN date END DESC,
            CASE WHEN :sortBy = 'DATE_ASC' THEN date END ASC,
            CASE WHEN :sortBy = 'AMOUNT_DESC' THEN ABS(amount) END DESC,
            CASE WHEN :sortBy = 'AMOUNT_ASC' THEN ABS(amount) END ASC
    """)
    fun getFilteredTransactions(
        searchQuery: String = "",
        category: String? = null,
        isExpense: Boolean? = null,
        startDate: Long = 0L,
        endDate: Long = Long.MAX_VALUE,
        sortBy: String = "DATE_DESC"
    ): Flow<List<Transaction>>

    // Reporting
    @Query("SELECT category, SUM(amount) as totalAmount FROM transactions WHERE isExpense = 1 GROUP BY category")
    fun getSpendingByCategory(): Flow<List<CategorySpending>>

    // Budgets
    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    @Query("SELECT COUNT(*) FROM budgets")
    suspend fun getBudgetCount(): Int
}

data class CategorySpending(
    val category: String,
    val totalAmount: Double
)
