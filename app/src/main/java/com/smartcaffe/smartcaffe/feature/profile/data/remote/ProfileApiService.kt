package com.smartcaffe.smartcaffe.feature.profile.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.auth.data.dto.UserDto
import retrofit2.Response
import retrofit2.http.GET

interface ProfileApiService {

    @GET("profile")
    suspend fun getProfile(): Response<BaseResponse<UserDto>>
}