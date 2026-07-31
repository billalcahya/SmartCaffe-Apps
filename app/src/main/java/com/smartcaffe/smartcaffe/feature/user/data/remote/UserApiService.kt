package com.smartcaffe.smartcaffe.feature.user.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.auth.data.dto.UserDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface UserApiService {

    @GET("users")
    suspend fun getUsers(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<BaseResponse<List<UserDto>>>
}