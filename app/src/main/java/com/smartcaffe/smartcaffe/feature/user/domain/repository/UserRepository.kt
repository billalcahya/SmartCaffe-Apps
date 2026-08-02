package com.smartcaffe.smartcaffe.feature.user.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.user.domain.model.User
import com.smartcaffe.smartcaffe.feature.user.domain.model.UserListResult

interface UserRepository {
    suspend fun getUsers(
        search: String? = null,
        role: String? = null,
        page: Int = 1
    ): ApiResult<UserListResult>

    suspend fun getUserById(id: String): ApiResult<User>

    suspend fun createUser(
        name: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<User>

    suspend fun deleteUser(id: String): ApiResult<Unit>
}