package com.smartcaffe.smartcaffe.feature.user.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.user.domain.model.User
import com.smartcaffe.smartcaffe.feature.user.domain.repository.UserRepository
import javax.inject.Inject

class CreateUserUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<User> {
        // Validation
        if (name.isBlank()) return ApiResult.Error("Nama tidak boleh kosong")
        if (email.isBlank() || !email.contains("@")) return ApiResult.Error("Email tidak valid")
        if (password.length < 6) return ApiResult.Error("Password minimal 6 karakter")
        if (role.isBlank()) return ApiResult.Error("Role harus dipilih")

        return repository.createUser(name, email, password, role)
    }
}