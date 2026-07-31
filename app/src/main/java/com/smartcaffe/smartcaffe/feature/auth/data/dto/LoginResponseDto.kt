package com.smartcaffe.smartcaffe.feature.auth.data.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
    @SerializedName("token")
    val token: String,

    @SerializedName("user")
    val user: UserDto
)