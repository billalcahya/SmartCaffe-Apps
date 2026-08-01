package com.smartcaffe.smartcaffe.feature.category.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.category.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.category.data.remote.CategoryApiService
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.category.domain.repository.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryApiService: CategoryApiService
) : CategoryRepository {

    override suspend fun getCategories(): ApiResult<List<Category>> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                categoryApiService.getCategories()
            }.mapData { list -> list.map { it.toDomain() } }
        }
    }
}

private suspend fun <T> safeApiCall(
    call: suspend () -> Response<BaseResponse<T>>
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
