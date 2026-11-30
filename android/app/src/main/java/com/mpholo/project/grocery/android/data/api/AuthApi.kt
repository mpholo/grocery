package com.mpholo.project.grocery.android.data.api

import com.mpholo.project.grocery.android.data.model.LoginRequest
import com.mpholo.project.grocery.android.data.model.LoginResponse
import com.mpholo.project.grocery.android.data.model.PendingUser
import com.mpholo.project.grocery.android.data.model.SignupRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Auth + superadmin admin endpoints. */
interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("api/auth/signup")
    suspend fun signup(@Body body: SignupRequest): Response<Unit>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Query("identifier") identifier: String): Response<Unit>

    @GET("api/admin/pending")
    suspend fun pending(): List<PendingUser>

    @POST("api/admin/users/{id}/approve")
    suspend fun approve(@Path("id") userId: Long): Response<Unit>

    @POST("api/admin/users/{id}/reject")
    suspend fun reject(@Path("id") userId: Long): Response<Unit>
}
