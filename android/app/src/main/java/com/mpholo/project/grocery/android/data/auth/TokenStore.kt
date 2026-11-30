package com.mpholo.project.grocery.android.data.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The signed-in session: null token = logged out. */
data class AuthState(
    val token: String?,
    val username: String?,
    val role: String?
) {
    val isAuthenticated: Boolean get() = !token.isNullOrEmpty()
    val isSuperadmin: Boolean get() = role == "ROLE_SUPERADMIN"
}

/** Persists the JWT + basic profile and exposes auth state as a flow the UI observes. */
class TokenStore(context: Context) {

    private val prefs = context.getSharedPreferences("grocery_auth", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun token(): String? = prefs.getString(KEY_TOKEN, null)

    fun save(token: String, username: String?, role: String?) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ROLE, role)
            .apply()
        _state.value = load()
    }

    fun clear() {
        prefs.edit().clear().apply()
        _state.value = load()
    }

    private fun load() = AuthState(
        token = prefs.getString(KEY_TOKEN, null),
        username = prefs.getString(KEY_USERNAME, null),
        role = prefs.getString(KEY_ROLE, null)
    )

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_ROLE = "role"
    }
}
