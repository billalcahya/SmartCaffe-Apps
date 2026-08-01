package com.smartcaffe.smartcaffe.feature.product.domain.model

data class Product(
    val id: String = "",
    val name: String = "",
    val categoryName: String = "",
    val categoryId: String = "",
    val price: Double = 0.0,
    val description: String? = null,
    val imageUrl: String? = null,
    val isActive: Boolean = true,
    val stock: Int = 0
)

data class PaginationMeta(
    val total: Int,
    val perPage: Int,
    val page: Int,
    val totalPages: Int
)

data class ProductListResult(
    val products: List<Product>,
    val meta: PaginationMeta
)