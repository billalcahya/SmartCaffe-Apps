package com.smartcaffe.smartcaffe.feature.user.data.dto

import com.google.gson.annotations.SerializedName

data class CreateUserRequestDto(
    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("role")
    val role: String
)