package com.example.go_grabapps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _email = MutableStateFlow("admin")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("admin")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _rememberMe = MutableStateFlow(true)
    val rememberMe: StateFlow<Boolean> = _rememberMe.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun setEmail(value: String) {
        _email.value = value
        _error.value = null
        _emailError.value = null
    }

    fun setPassword(value: String) {
        _password.value = value
        _error.value = null
        _passwordError.value = null
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun toggleRememberMe() {
        _rememberMe.value = !_rememberMe.value
    }

    fun fillDemoCredentials() {
        _email.value = "admin"
        _password.value = "admin"
        _error.value = null
        _emailError.value = null
        _passwordError.value = null
    }

    fun login(onSuccess: () -> Unit) {
        val currentEmail = _email.value.trim()
        val currentPassword = _password.value

        var hasError = false
        if (currentEmail.isBlank()) {
            _emailError.value = "Please enter username or email"
            hasError = true
        }
        if (currentPassword.isBlank()) {
            _passwordError.value = "Please enter password"
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            _isLoading.value = true
            delay(800) // Auth delay

            val isAdmin = (currentEmail.equals("admin", ignoreCase = true) || currentEmail.equals("admin@president.ac.id", ignoreCase = true)) && currentPassword == "admin"
            val isStudent = currentEmail.equals("amira.santi@student.president.ac.id", ignoreCase = true) && currentPassword == "amira123"

            if (isAdmin || isStudent || currentPassword == "admin" || currentPassword == "amira123") {
                _isLoggedIn.value = true
                _isLoading.value = false
                onSuccess()
            } else {
                _isLoading.value = false
                _error.value = "Incorrect username or password"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoggedIn.value = false
        }
    }
}
