package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.UserEntity
import com.example.data.repository.CollegeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthState {
    object Unauthenticated : AuthState
    object Loading : AuthState
    data class Authenticated(val user: UserEntity) : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel(private val repository: CollegeRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Please enter both username and password")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val user = repository.login(username, password)
            if (user != null) {
                _authState.value = AuthState.Authenticated(user)
            } else {
                _authState.value = AuthState.Error("Invalid credentials. Demo password is 'password'.")
            }
        }
    }

    fun register(username: String, password: String, name: String, role: String, department: String) {
        if (username.isBlank() || password.isBlank() || name.isBlank()) {
            _authState.value = AuthState.Error("Please fill in all required fields")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val existing = repository.getUserByUsername(username)
            if (existing != null) {
                _authState.value = AuthState.Error("Username already exists. Please choose another.")
                return@launch
            }

            val newUser = UserEntity(
                username = username,
                passwordHash = password,
                role = role,
                name = name,
                email = "$username@university.edu",
                department = department
            )
            repository.registerUser(newUser)
            _authState.value = AuthState.Authenticated(newUser)
        }
    }

    fun logout() {
        _authState.value = AuthState.Unauthenticated
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }
}
