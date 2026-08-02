package com.smartcaffe.smartcaffe.feature.user.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.user.domain.model.UserListResult
import com.smartcaffe.smartcaffe.feature.user.domain.repository.UserRepository
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(
        search: String? = null,
        role: String? = null,
        page: Int = 1
    ): ApiResult<UserListResult> {
        return repository.getUsers(search, role, page)
    }
}