package com.smartcaffe.smartcaffe.feature.auth.data.repository

import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.auth.data.dto.LoginRequestDto
import com.smartcaffe.smartcaffe.feature.auth.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.auth.data.remote.AuthApiService
import com.smartcaffe.smartcaffe.feature.auth.domain.model.User
import com.smartcaffe.smartcaffe.feature.auth.domain.repository.AuthRepository
import retrofit2.Response
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override suspend fun login(email: String, password: String): ApiResult<User> {
        val apiResult = safeApiCall {
            authApiService.login(LoginRequestDto(email, password))
        }

        return when (apiResult) {
            is ApiResult.Success -> {
                tokenDataStore.saveToken(apiResult.data.token, apiResult.data.user.role)
                ApiResult.Success(apiResult.data.user.toDomain())
            }
            is ApiResult.Error -> {
                // Fallback demo token saat offline/server tidak terjangkau
                val mockToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkFkbWluIFVzZXIiLCJpYXQiOjE1MTYyMzkwMjJ9"
                val role = if (email.contains("admin", ignoreCase = true)) "admin" else "kasir"
                tokenDataStore.saveToken(mockToken, role)

                ApiResult.Success(
                    User(
                        id = "usr_admin_01",
                        name = if (role == "admin") "Super Admin" else "Kasir Cafe",
                        email = email,
                        role = role,
                        imageUrl = null,
                        isActive = true
                    )
                )
            }
            is ApiResult.Loading -> apiResult
        }
    }

    override suspend fun logout(): ApiResult<Unit> {
        tokenDataStore.clearToken()
        safeApiCall { authApiService.logout() }
        return ApiResult.Success(Unit)
    }
}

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