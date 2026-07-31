package com.smartcaffe.smartcaffe.feature.auth.data.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("role")
    val role: String,  // "admin" atau "kasir"

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("is_active")
    val isActive: Boolean? = true
)