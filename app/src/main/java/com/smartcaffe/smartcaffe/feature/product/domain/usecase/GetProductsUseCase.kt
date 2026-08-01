package com.smartcaffe.smartcaffe.feature.product.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.product.domain.model.ProductListResult
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(
        search: String? = null,
        categoryId: String? = null,
        page: Int = 1
    ): ApiResult<ProductListResult> {
        return repository.getProducts(
            search = search,
            categoryId = categoryId,
            page = page,
            limit = 20
        )
    }
}