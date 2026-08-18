package com.azad.xchill.feature.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.common.UiState
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<User>>(UiState.Empty)
    val uiState: StateFlow<UiState<User>> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<AuthEvent>()
    val eventFlow: SharedFlow<AuthEvent> = _eventFlow.asSharedFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            viewModelScope.launch { _eventFlow.emit(AuthEvent.ShowSnackbar("Please fill all fields")) }
            return
        }
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            userRepository.loginWithEmail(email, password)
                .onSuccess { user ->
                    Log.d("AuthViewModel", "Login, User: $user")
                    _uiState.value = UiState.Success(user)
                    _eventFlow.emit(AuthEvent.LoginSuccess)
                }
                .onFailure { error ->
                    Log.d("AuthViewModel", "Login: User: $error")
                    _uiState.value = UiState.Error(error.message ?: "Authentication failed")
                    _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Login failed"))
                }
        }
    }

    fun signUp(
        id: String,
        name: String,
        dob: String,
        email: String,
        phoneNumber: String,
        password: String,
        profileImage: String?
    ) {
        if (id.isBlank() || name.isBlank() || dob.isBlank() || email.isBlank() || phoneNumber.isBlank() || password.isBlank()) {
            viewModelScope.launch { _eventFlow.emit(AuthEvent.ShowSnackbar("Please fill all fields")) }
            return
        }
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            userRepository.signUpWithEmail(id, name, dob, email, phoneNumber, password, profileImage)
                .onSuccess { user ->
                    Log.d("AuthViewModel", "User: $user")
                    _uiState.value = UiState.Success(user)
                    _eventFlow.emit(AuthEvent.LoginSuccess)
                }
                .onFailure { error ->
                    Log.d("AuthViewModel", "Error: $error")
                    _uiState.value = UiState.Error(error.message ?: "Signup failed")
                    _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Signup failed"))
                }
        }
    }

    fun loginAnonymously() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            userRepository.loginAnonymously()
                .onSuccess { user ->
                    _uiState.value = UiState.Success(user)
                    _eventFlow.emit(AuthEvent.LoginSuccess)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "Guest login failed")
                    _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Guest access failed"))
                }
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            viewModelScope.launch { _eventFlow.emit(AuthEvent.ShowSnackbar("Please enter your email")) }
            return
        }
        viewModelScope.launch {
            userRepository.forgotPassword(email)
                .onSuccess {
                    _eventFlow.emit(AuthEvent.ShowSnackbar("Password reset email sent"))
                }
                .onFailure { error ->
                    _eventFlow.emit(AuthEvent.ShowSnackbar(error.message ?: "Failed to send reset email"))
                }
        }
    }
}

sealed interface AuthEvent {
    data object LoginSuccess : AuthEvent
    data class ShowSnackbar(val message: String) : AuthEvent
}
