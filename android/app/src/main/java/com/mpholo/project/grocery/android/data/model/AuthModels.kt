package com.mpholo.project.grocery.android.data.model

/** POST /api/auth/login */
data class LoginRequest(val username: String, val password: String)

data class LoginResponse(
    val token: String,
    val userId: Long?,
    val username: String?,
    val role: String?,
    val firstName: String?,
    val lastName: String?,
    val expiresInMs: Long = 0
)

/** POST /api/auth/signup (no credentials yet — set at activation) */
data class SignupRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String?
)

/** A signup awaiting superadmin approval (GET /api/admin/pending). */
data class PendingUser(
    val userId: Long,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val createdDate: String?
)
