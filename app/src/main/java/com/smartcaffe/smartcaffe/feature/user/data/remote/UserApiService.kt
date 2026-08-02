package com.smartcaffe.smartcaffe.feature.user.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.user.data.dto.CreateUserRequestDto
import com.smartcaffe.smartcaffe.feature.user.data.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApiService {

    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("page") page: Int? = 1,
        @Query("limit") limit: Int? = 20
    ): Response<BaseResponse<List<UserDto>>>

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: String
    ): Response<BaseResponse<UserDto>>

    @POST("users")
    suspend fun createUser(
        @Body request: CreateUserRequestDto
    ): Response<BaseResponse<UserDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") id: String
    ): Response<BaseResponse<Unit>>
}