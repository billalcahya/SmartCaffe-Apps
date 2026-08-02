package com.smartcaffe.smartcaffe.feature.user.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.user.data.dto.CreateUserRequestDto
import com.smartcaffe.smartcaffe.feature.user.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.user.data.remote.UserApiService
import com.smartcaffe.smartcaffe.feature.user.domain.model.PaginationMeta
import com.smartcaffe.smartcaffe.feature.user.domain.model.User
import com.smartcaffe.smartcaffe.feature.user.domain.model.UserListResult
import com.smartcaffe.smartcaffe.feature.user.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApiService: UserApiService
) : UserRepository {

    override suspend fun getUsers(
        search: String?,
        role: String?,
        page: Int
    ): ApiResult<UserListResult> {
        return withContext(Dispatchers.IO) {
            try {
                val response = userApiService.getUsers(search, role, page)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val domainUsers = body.data.map { it.toDomain() }
                        ApiResult.Success(
                            UserListResult(
                                users = domainUsers,
                                meta = PaginationMeta(total = domainUsers.size, perPage = 20, page = page, totalPages = 1)
                            )
                        )
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal memuat daftar user")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun getUserById(id: String): ApiResult<User> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                userApiService.getUserById(id)
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun createUser(
        name: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val request = CreateUserRequestDto(name, email, password, role)
                val response = userApiService.createUser(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal membuat user")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun deleteUser(id: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                userApiService.deleteUser(id)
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