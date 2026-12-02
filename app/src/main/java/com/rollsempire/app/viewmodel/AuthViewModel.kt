package com.rollsempire.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rollsempire.app.data.repository.UserRepository
import com.rollsempire.app.data.repository.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val phone: String = "",
    val name: String = "",
    val password: String = "",
    val isLoginMode: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val userSession: StateFlow<UserSession> = userRepository.userSession.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSession()
    )

    fun onPhoneChanged(phone: String) {
        _uiState.value = _uiState.value.copy(phone = phone, error = null)
    }

    fun onNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(isLoginMode = !_uiState.value.isLoginMode, error = null)
    }

    fun submit() {
        val state = _uiState.value
        if (state.phone.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Please fill all fields")
            return
        }

        if (!state.isLoginMode && state.name.isBlank()) {
            _uiState.value = state.copy(error = "Name is required for registration")
            return
        }

        _uiState.value = state.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val success = if (state.isLoginMode) {
                userRepository.login(state.phone, state.password)
            } else {
                userRepository.register(state.name, state.phone, state.password)
            }

            if (success) {
                _uiState.value = state.copy(isLoading = false, isSuccess = true)
            } else {
                val errorMsg = if (state.isLoginMode) "Invalid phone or password" else "User already exists"
                _uiState.value = state.copy(isLoading = false, error = errorMsg)
            }
        }
    }

    fun logout() {
        userRepository.logout()
    }
}
