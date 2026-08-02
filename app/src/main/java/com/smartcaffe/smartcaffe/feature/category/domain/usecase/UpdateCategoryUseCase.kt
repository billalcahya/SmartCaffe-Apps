package com.smartcaffe.smartcaffe.feature.category.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class UpdateCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: String, name: String, description: String? = null): ApiResult<Category> {
        if (name.isBlank()) {
            return ApiResult.Error("Nama kategori tidak boleh kosong")
        }

        return repository.updateCategory(id, name, description)
    }
}
