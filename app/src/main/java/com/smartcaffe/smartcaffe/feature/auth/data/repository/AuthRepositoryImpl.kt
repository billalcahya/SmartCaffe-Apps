package com.smartcaffe.smartcaffe.feature.auth.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import com.smartcaffe.smartcaffe.feature.auth.data.dto.LoginRequestDto
import com.smartcaffe.smartcaffe.feature.auth.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.auth.data.remote.AuthApiService
import com.smartcaffe.smartcaffe.feature.auth.domain.model.User
import com.smartcaffe.smartcaffe.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override suspend fun login(email: String, password: String): ApiResult<User> {
        return safeApiCall {
            authApiService.login(LoginRequestDto(email, password))
        }.mapData { loginResponse ->
            // Save token & role ke DataStore
            runBlocking {
                tokenDataStore.saveToken(loginResponse.token, loginResponse.user.role)
            }
            // Return user domain model
            loginResponse.user.toDomain()
        }
    }

    override suspend fun logout(): ApiResult<Unit> {
        return safeApiCall {
            authApiService.logout()
        }.also {
            // Clear token dari DataStore saat logout
            runBlocking {
                tokenDataStore.clearToken()
            }
        }
    }
}

// Helper function untuk safe API call (error handling)
private suspend fun <T> safeApiCall(call: suspend () -> Response<BaseResponse<T>>): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                ApiResult.Success(body.data)
            } else {
                ApiResult.Error(body?.message ?: "Respon tidak valid")
            }
        } else {
            ApiResult.Error("Error ${response.code()}")
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

// Extension function untuk map data dari ApiResult
private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}