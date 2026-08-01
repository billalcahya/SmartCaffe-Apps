package com.smartcaffe.smartcaffe.feature.product.presentation.list

import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product

data class ProductListUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLastPage: Boolean = false,
    val isLoadingMore: Boolean = false,
    val restockProductTarget: Product? = null
)