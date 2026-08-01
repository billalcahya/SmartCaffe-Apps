package com.smartcaffe.smartcaffe.feature.category.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category

interface CategoryRepository {
    suspend fun getCategories(): ApiResult<List<Category>>
}