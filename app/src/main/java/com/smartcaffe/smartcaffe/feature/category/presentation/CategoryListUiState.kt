package com.smartcaffe.smartcaffe.feature.category.presentation

import com.smartcaffe.smartcaffe.feature.category.domain.model.Category

data class CategoryListUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val showDialog: Boolean = false,
    val dialogMode: DialogMode = DialogMode.ADD,  // ADD atau EDIT
    val selectedCategory: Category? = null,
    val isSaving: Boolean = false,
    val isRefreshing: Boolean = false,
    val formName: String = "",
    val formDescription: String = "",
    val formIconName: String = "coffee"
) {
    val filteredCategories: List<Category>
        get() = if (searchQuery.isBlank()) {
            categories
        } else {
            categories.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        (it.description?.contains(searchQuery, ignoreCase = true) == true)
            }
        }

    val totalCategories: Int
        get() = categories.size

    val totalProducts: Int
        get() = categories.sumOf { it.productCount }
}

enum class DialogMode {
    ADD, EDIT
}