package com.example.pamucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pamucp2.repositori.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun getUsername(): String = authRepository.getUsername()

    fun getEmail(): String = authRepository.getEmail()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = {
                    _uiState.value = LoginUiState(isLoginSuccess = true)
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState(
                        isLoading = false,
                        errorMessage = error.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            val result = authRepository.register(username, email, password)
            result.fold(
                onSuccess = {
                    _uiState.value = LoginUiState(isRegisterSuccess = true)
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState(
                        isLoading = false,
                        errorMessage = error.message ?: "Registrasi gagal"
                    )
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = LoginUiState()
    }

    fun resetState() {
        _uiState.value = LoginUiState()
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoginViewModel(authRepository) as T
                }
            }
    }
}