package com.smartcaffe.smartcaffe.feature.category.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(): ApiResult<List<Category>> {
        return repository.getCategories()
    }
}