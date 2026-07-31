package com.smartcaffe.smartcaffe.feature.auth.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String,  // "admin" atau "kasir"
    val imageUrl: String? = null,
    val isActive: Boolean? = true
)