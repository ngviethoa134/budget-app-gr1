package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.SessionManager
import com.example.myapplication.data.Transaction
import com.example.myapplication.data.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    private val sessionManager = SessionManager(application)
    
    val allTransactions: StateFlow<List<Transaction>>
    val currency: StateFlow<String> = sessionManager.currency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")
    
    val displayName: StateFlow<String> = sessionManager.displayName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "User")

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
        allTransactions = repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val totalIncome = repository.totalIncome.map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses = repository.totalExpenses.map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addTransaction(title: String, amount: Double, category: String, isExpense: Boolean) {
        viewModelScope.launch {
            repository.insert(
                Transaction(
                    title = title,
                    merchant = "",
                    amount = amount,
                    category = category,
                    date = System.currentTimeMillis(),
                    isExpense = isExpense
                )
            )
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insert(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }
}
