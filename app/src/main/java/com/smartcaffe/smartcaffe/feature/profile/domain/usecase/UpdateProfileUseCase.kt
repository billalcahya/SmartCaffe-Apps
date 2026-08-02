package com.smartcaffe.smartcaffe.feature.profile.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile
import com.smartcaffe.smartcaffe.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(name: String, email: String): ApiResult<Profile> {
        return repository.updateProfile(name, email)
    }
}