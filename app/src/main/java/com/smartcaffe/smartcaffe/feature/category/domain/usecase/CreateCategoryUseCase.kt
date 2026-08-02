package com.smartcaffe.smartcaffe.feature.category.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class CreateCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(name: String, description: String? = null): ApiResult<Category> {
        // Validation
        if (name.isBlank()) {
            return ApiResult.Error("Nama kategori tidak boleh kosong")
        }

        return repository.createCategory(name, description)
    }
}