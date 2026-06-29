package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.SessionManager
import com.example.myapplication.data.Transaction
import com.example.myapplication.data.TransactionRepository
import kotlinx.coroutines.flow.*

data class HistoryUiState(
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val startDate: Long = 0L,
    val endDate: Long = Long.MAX_VALUE,
    val sortBy: String = "DATE_DESC"
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    private val sessionManager = SessionManager(application)
    
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState = _uiState.asStateFlow()

    val currency: StateFlow<String> = sessionManager.currency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
    }

    val transactionList: StateFlow<List<Transaction>> = _uiState.flatMapLatest { state ->
        repository.getFilteredTransactions(
            searchQuery = state.searchQuery,
            category = state.selectedCategory,
            isExpense = null, // Showing both income and expense in history by default
            startDate = state.startDate,
            endDate = state.endDate,
            sortBy = state.sortBy
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSort(sort: String) {
        _uiState.update { it.copy(sortBy = sort) }
    }

    fun updateCategory(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateDateRange(start: Long?, end: Long?) {
        _uiState.update { 
            it.copy(
                startDate = start ?: 0L,
                endDate = end ?: Long.MAX_VALUE
            )
        }
    }
}
