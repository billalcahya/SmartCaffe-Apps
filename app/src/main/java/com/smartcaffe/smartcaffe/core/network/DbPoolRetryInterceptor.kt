package com.smartcaffe.smartcaffe.core.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DbPoolRetryInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response = chain.proceed(request)

        var attempt = 0
        val maxRetries = 2

        while (!response.isSuccessful && attempt < maxRetries) {
            val isDbPoolError = try {
                val peekBody = response.peekBody(1024 * 1024).string()
                peekBody.contains("EMAXCONNSESSION", ignoreCase = true) ||
                        peekBody.contains("max clients reached", ignoreCase = true) ||
                        peekBody.contains("pool_size", ignoreCase = true)
            } catch (e: Exception) {
                false
            }

            val isServerBusy = response.code == 503 || response.code == 429 || response.code == 504

            if (isDbPoolError || isServerBusy) {
                attempt++
                response.close()
                try {
                    // Exponential backoff delay (750ms, 1500ms) before retrying HTTP call
                    Thread.sleep(750L * attempt)
                } catch (_: Exception) {
                }
                response = chain.proceed(request)
            } else {
                break
            }
        }

        return response
    }
}

fun String.toUserFriendlyErrorMessage(): String {
    return when {
        contains("EMAXCONNSESSION", ignoreCase = true) ||
                contains("max clients reached", ignoreCase = true) ||
                contains("pool_size", ignoreCase = true) ->
            "Server database sedang sibuk (koneksi penuh). Silakan coba beberapa saat lagi."
        contains("Unable to resolve host", ignoreCase = true) ||
                contains("Failed to connect", ignoreCase = true) ->
            "Koneksi internet bermasalah. Periksa koneksi Anda."
        contains("timeout", ignoreCase = true) ->
            "Koneksi ke server terputus (timeout). Silakan coba lagi."
        else -> this
    }
}
