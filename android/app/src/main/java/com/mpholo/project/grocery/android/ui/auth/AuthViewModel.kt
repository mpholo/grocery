package com.mpholo.project.grocery.android.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mpholo.project.grocery.android.data.AppGraph
import com.mpholo.project.grocery.android.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

class AuthViewModel(
    private val repo: AuthRepository = AppGraph.authRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    /** On success the TokenStore flips to authenticated and the app swaps to the main UI. */
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Enter your username and password") }
            return
        }
        _state.update { it.copy(loading = true, error = null, info = null) }
        viewModelScope.launch {
            try {
                repo.login(username, password)
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = loginError(e)) }
            }
        }
    }

    fun signup(firstName: String, lastName: String, email: String, phone: String, onDone: () -> Unit) {
        if (firstName.isBlank() || email.isBlank()) {
            _state.update { it.copy(error = "First name and email are required") }
            return
        }
        _state.update { it.copy(loading = true, error = null, info = null) }
        viewModelScope.launch {
            try {
                repo.signup(firstName, lastName, email, phone)
                _state.update {
                    it.copy(
                        loading = false,
                        info = "Thanks! An admin will review your request and email you a link to set up your account."
                    )
                }
                onDone()
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = message(e)) }
            }
        }
    }

    fun forgotPassword(identifier: String, onDone: () -> Unit) {
        if (identifier.isBlank()) {
            _state.update { it.copy(error = "Enter your username or email") }
            return
        }
        _state.update { it.copy(loading = true, error = null, info = null) }
        viewModelScope.launch {
            try {
                repo.forgotPassword(identifier)
            } catch (e: Exception) {
                // Intentionally ignore — never reveal whether an account exists.
            }
            _state.update {
                it.copy(loading = false, info = "If an account matches, we've emailed a reset link.")
            }
            onDone()
        }
    }

    fun consumeError() = _state.update { it.copy(error = null) }
    fun consumeInfo() = _state.update { it.copy(info = null) }

    private fun loginError(e: Exception): String =
        if (e is HttpException && e.code() == 401)
            "Invalid credentials, or your account isn't active yet."
        else message(e)

    private fun message(e: Exception): String =
        e.message ?: "Something went wrong. Please try again."
}
