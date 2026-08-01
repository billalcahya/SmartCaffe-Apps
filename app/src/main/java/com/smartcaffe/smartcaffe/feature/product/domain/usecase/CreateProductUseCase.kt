package com.smartcaffe.smartcaffe.feature.product.domain.usecase

import android.net.Uri
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
import javax.inject.Inject

class CreateProductUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(product: Product, imageUri: Uri? = null): ApiResult<Product> {
        // Validation
        if (product.name.isBlank()) {
            return ApiResult.Error("Nama produk tidak boleh kosong")
        }
        if (product.categoryId.isBlank()) {
            return ApiResult.Error("Kategori harus dipilih")
        }
        if (product.price <= 0) {
            return ApiResult.Error("Harga harus lebih dari 0")
        }

        return repository.createProduct(product, imageUri)
    }
}