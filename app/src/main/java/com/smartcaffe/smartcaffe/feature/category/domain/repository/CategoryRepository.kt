package com.smartcaffe.smartcaffe.feature.category.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category

interface CategoryRepository {
    suspend fun getCategories(): ApiResult<List<Category>>

    suspend fun getCategoryById(id: String): ApiResult<Category>

    suspend fun createCategory(name: String, description: String? = null): ApiResult<Category>

    suspend fun updateCategory(id: String, name: String, description: String? = null): ApiResult<Category>

    suspend fun deleteCategory(id: String): ApiResult<Unit>
}