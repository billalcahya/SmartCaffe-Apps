package com.smartcaffe.smartcaffe.feature.profile.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile

interface ProfileRepository {
    suspend fun getProfile(): ApiResult<Profile>

    suspend fun updateProfile(name: String, email: String): ApiResult<Profile>

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): ApiResult<Unit>
}