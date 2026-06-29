package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.SupabaseClient
import com.example.myapplication.data.SessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)
    var isAuthenticated by mutableStateOf(false)

    fun signUp() {
        viewModelScope.launch {
            isLoading = true
            try {
                SupabaseClient.client.auth.signUpWith(Email) {
                    email = this@AuthViewModel.email
                    password = this@AuthViewModel.password
                }
                authError = "Check your email for confirmation"
            } catch (e: Exception) {
                authError = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            isLoading = true
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    email = this@AuthViewModel.email
                    password = this@AuthViewModel.password
                }
                sessionManager.saveLogin(true)
                isAuthenticated = true
            } catch (e: Exception) {
                authError = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
                sessionManager.clearSession()
                onSuccess()
            } catch (e: Exception) {
                authError = e.message
            }
        }
    }
}
