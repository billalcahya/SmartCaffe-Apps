package com.smartcaffe.smartcaffe.feature.profile.domain.model

data class Profile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val createdAt: String? = null
)