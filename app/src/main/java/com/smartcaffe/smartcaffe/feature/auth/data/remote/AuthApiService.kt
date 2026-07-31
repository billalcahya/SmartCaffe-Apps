package com.smartcaffe.smartcaffe.feature.auth.data.remote

import com.smartcaffe. smartcaffe.core.network.BaseResponse
import com.smartcaffe. smartcaffe.feature.auth.data.dto.LoginRequestDto
import com.smartcaffe.smartcaffe.feature.auth.data.dto.LoginResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<BaseResponse<LoginResponseDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<BaseResponse<Unit>>
}