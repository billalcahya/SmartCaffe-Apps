package com.smartcaffe.smartcaffe.feature.category.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.category.data.dto.CategoryDto
import com.smartcaffe.smartcaffe.feature.category.data.dto.CategoryRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CategoryApiService {

    @GET("categories")
    suspend fun getCategories(): Response<BaseResponse<List<CategoryDto>>>

    @POST("categories")
    suspend fun createCategory(
        @Body request: CategoryRequestDto
    ): Response<BaseResponse<CategoryDto>>

    @GET("categories/{id}")
    suspend fun getCategoryById(
        @Path("id") id: String
    ): Response<BaseResponse<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body request: CategoryRequestDto
    ): Response<BaseResponse<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: String
    ): Response<BaseResponse<Unit>>
}