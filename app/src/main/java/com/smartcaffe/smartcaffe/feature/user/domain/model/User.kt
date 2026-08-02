package com.smartcaffe.smartcaffe.feature.user.domain.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",  // "admin" atau "kasir"
    val isActive: Boolean = true,
    val createdAt: String? = null
)

data class PaginationMeta(
    val total: Int = 0,
    val perPage: Int = 20,
    val page: Int = 1,
    val totalPages: Int = 1
)

data class UserListResult(
    val users: List<User> = emptyList(),
    val meta: PaginationMeta = PaginationMeta()
)