package com.smartcaffe.smartcaffe.feature.auth.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.auth.domain.model.User
import com.smartcaffe.smartcaffe.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): ApiResult<User> {
        // Validation
        if (email.isBlank() || password.isBlank()) {
            return ApiResult.Error("Email dan password tidak boleh kosong")
        }

        if (!email.contains("@")) {
            return ApiResult.Error("Format email tidak valid")
        }

        if (password.length < 6) {
            return ApiResult.Error("Password minimal 6 karakter")
        }

        // Call repository
        return authRepository.login(email, password)
    }
}