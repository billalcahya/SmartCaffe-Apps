package com.smartcaffe.smartcaffe.core.network

import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenDataStore.getToken() }

        val request = if (!token.isNullOrEmpty()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)

        // Jika server mengembalikan HTTP 401 Unauthorized (Token Kadaluwarsa / Expired)
        if (response.code == 401) {
            runBlocking {
                tokenDataStore.clearToken()
            }
        }

        return response
    }
}