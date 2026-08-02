package com.smartcaffe.smartcaffe.feature.category.data.repository

import com.google.gson.Gson
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.category.data.dto.CategoryRequestDto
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

    override suspend fun getCategoryById(id: String): ApiResult<Category> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                categoryApiService.getCategoryById(id)
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun createCategory(name: String, description: String?): ApiResult<Category> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                categoryApiService.createCategory(CategoryRequestDto(name = name, description = description))
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun updateCategory(id: String, name: String, description: String?): ApiResult<Category> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                categoryApiService.updateCategory(id, CategoryRequestDto(name = name, description = description))
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun deleteCategory(id: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = categoryApiService.deleteCategory(id)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        ApiResult.Success(Unit)
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal menghapus kategori")
                    }
                } else {
                    ApiResult.Error(extractErrorMessage(response))
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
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
            ApiResult.Error(extractErrorMessage(response))
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun extractErrorMessage(response: Response<*>): String {
    return try {
        val errorString = response.errorBody()?.string()
        if (!errorString.isNullOrBlank()) {
            val gson = Gson()
            val baseResp = gson.fromJson(errorString, BaseResponse::class.java)
            baseResp?.message ?: "Error ${response.code()}: $errorString"
        } else {
            "Error ${response.code()}"
        }
    } catch (e: Exception) {
        "Error ${response.code()}"
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}
