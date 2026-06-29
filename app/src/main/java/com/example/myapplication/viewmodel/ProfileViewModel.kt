package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.SupabaseClient
import com.example.myapplication.data.SessionManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)

    val displayName: StateFlow<String> = sessionManager.displayName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "User")

    val currency: StateFlow<String> = sessionManager.currency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    val userEmail: String? = SupabaseClient.client.auth.currentUserOrNull()?.email

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            sessionManager.updateDisplayName(name)
        }
    }

    fun updateCurrency(currency: String) {
        viewModelScope.launch {
            sessionManager.updateCurrency(currency)
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
                sessionManager.clearSession()
                onSuccess()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
