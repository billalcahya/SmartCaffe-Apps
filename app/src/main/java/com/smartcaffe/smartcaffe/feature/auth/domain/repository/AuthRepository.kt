package com.smartcaffe.smartcaffe.feature.auth.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.auth.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<User>
    suspend fun logout(): ApiResult<Unit>
}