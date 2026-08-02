package com.smartcaffe.smartcaffe.feature.profile.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.profile.data.dto.ChangePasswordRequestDto
import com.smartcaffe.smartcaffe.feature.profile.data.dto.ProfileDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ProfileApiService {

    @GET("profile")
    suspend fun getProfile(): Response<BaseResponse<ProfileDto>>

    @PUT("profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ): Response<BaseResponse<ProfileDto>>

    @POST("profile/change-password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequestDto
    ): Response<BaseResponse<Unit>>
}

data class UpdateProfileRequestDto(
    val name: String,
    val email: String
)