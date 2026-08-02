package com.smartcaffe.smartcaffe.feature.profile.data.dto

import com.google.gson.annotations.SerializedName

data class ProfileDto(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("name")
    val name: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("role")
    val role: String = "",

    @SerializedName("created_at")
    val createdAt: String? = null
)

data class ChangePasswordRequestDto(
    @SerializedName("current_password")
    val currentPassword: String,

    @SerializedName("new_password")
    val newPassword: String,

    @SerializedName("confirm_password")
    val confirmPassword: String
)