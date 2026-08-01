package com.smartcaffe.smartcaffe.feature.product.domain.repository

import android.net.Uri
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.model.ProductListResult

interface ProductRepository {
    suspend fun getProducts(
        search: String? = null,
        categoryId: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): ApiResult<ProductListResult>

    suspend fun getProductById(id: String): ApiResult<Product>

    suspend fun createProduct(product: Product, imageUri: Uri? = null): ApiResult<Product>

    suspend fun updateProduct(id: String, product: Product, imageUri: Uri? = null): ApiResult<Product>

    suspend fun deleteProduct(id: String): ApiResult<Unit>
}