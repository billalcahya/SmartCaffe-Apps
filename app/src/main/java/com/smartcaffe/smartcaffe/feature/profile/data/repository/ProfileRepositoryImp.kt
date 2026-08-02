package com.smartcaffe.smartcaffe.feature.profile.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.profile.data.dto.ChangePasswordRequestDto
import com.smartcaffe.smartcaffe.feature.profile.data.remote.UpdateProfileRequestDto
import com.smartcaffe.smartcaffe.feature.profile.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.profile.data.remote.ProfileApiService
import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile
import com.smartcaffe.smartcaffe.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileApiService: ProfileApiService
) : ProfileRepository {

    override suspend fun getProfile(): ApiResult<Profile> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                profileApiService.getProfile()
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun updateProfile(name: String, email: String): ApiResult<Profile> {
        return withContext(Dispatchers.IO) {
            try {
                val request = UpdateProfileRequestDto(name, email)
                val response = profileApiService.updateProfile(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal update profil")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val request = ChangePasswordRequestDto(currentPassword, newPassword, confirmPassword)
                val response = profileApiService.changePassword(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        ApiResult.Success(Unit)
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal mengubah password")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}

private suspend fun <T> safeApiCall(
    call: suspend () -> Response<com.smartcaffe.smartcaffe.core.network.BaseResponse<T>>
): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                ApiResult.Success(body.data)
            } else {
                ApiResult.Error(body?.message ?: "Respon tidak valid")
            }
        } else {
            ApiResult.Error("Error ${response.code()}")
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}