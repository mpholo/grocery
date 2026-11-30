package com.mpholo.project.grocery.android.data

import com.mpholo.project.grocery.android.data.api.AuthApi
import com.mpholo.project.grocery.android.data.api.NetworkModule
import com.mpholo.project.grocery.android.data.auth.TokenStore
import com.mpholo.project.grocery.android.data.model.LoginRequest
import com.mpholo.project.grocery.android.data.model.PendingUser
import com.mpholo.project.grocery.android.data.model.SignupRequest

/** Login/signup/password-reset + superadmin approval, backed by the JWT API. */
class AuthRepository(
    private val api: AuthApi = NetworkModule.authApi,
    private val tokenStore: TokenStore = AppGraph.tokenStore
) {

    suspend fun login(username: String, password: String) {
        val r = api.login(LoginRequest(username.trim(), password))
        tokenStore.save(r.token, r.username ?: username.trim(), r.role)
    }

    suspend fun signup(firstName: String, lastName: String, email: String, phone: String?) {
        val resp = api.signup(
            SignupRequest(firstName.trim(), lastName.trim(), email.trim(), phone?.trim()?.ifBlank { null })
        )
        if (resp.code() == 409) throw IllegalStateException("That email is already registered.")
        if (!resp.isSuccessful) throw IllegalStateException("Sign up failed (${resp.code()})")
    }

    suspend fun forgotPassword(identifier: String) {
        api.forgotPassword(identifier.trim())
    }

    fun logout() = tokenStore.clear()

    suspend fun pending(): List<PendingUser> = api.pending()

    suspend fun approve(userId: Long) {
        val resp = api.approve(userId)
        if (!resp.isSuccessful) throw IllegalStateException("Approve failed (${resp.code()})")
    }

    suspend fun reject(userId: Long) {
        val resp = api.reject(userId)
        if (!resp.isSuccessful) throw IllegalStateException("Reject failed (${resp.code()})")
    }
}
