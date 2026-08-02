package com.smartcaffe.smartcaffe.feature.profile.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile
import com.smartcaffe.smartcaffe.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): ApiResult<Profile> {
        return repository.getProfile()
    }
}