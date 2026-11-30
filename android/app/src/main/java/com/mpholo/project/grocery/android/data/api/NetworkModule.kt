package com.mpholo.project.grocery.android.data.api

import com.mpholo.project.grocery.android.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Service locator for the Retrofit APIs. Attaches the JWT (when present) to
 * every request and clears the session on a 401. [tokenProvider] and
 * [onUnauthorized] are wired by AppGraph at startup.
 */
object NetworkModule {

    @Volatile
    var tokenProvider: () -> String? = { null }

    @Volatile
    var onUnauthorized: () -> Unit = {}

    val groceryApi: GroceryApi by lazy { retrofit(BuildConfig.BASE_URL).create(GroceryApi::class.java) }
    val authApi: AuthApi by lazy { retrofit(BuildConfig.BASE_URL).create(AuthApi::class.java) }

    private fun retrofit(baseUrl: String): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            // Attach the bearer token when we have one.
            .addInterceptor { chain ->
                val token = tokenProvider()
                val request = if (!token.isNullOrEmpty() && chain.request().header("Authorization") == null) {
                    chain.request().newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                val response = chain.proceed(request)
                // A 401 on anything other than the login/signup calls means the
                // session is gone — clear it so the app returns to the sign-in screen.
                if (response.code == 401 && !request.url.encodedPath.contains("/api/auth/")) {
                    onUnauthorized()
                }
                response
            }
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Kept for tests / explicit base-url construction.
    fun createApi(baseUrl: String): GroceryApi = retrofit(baseUrl).create(GroceryApi::class.java)
}
