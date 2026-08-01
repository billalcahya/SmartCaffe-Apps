package com.smartcaffe.smartcaffe.feature.product.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.GetCategoriesUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.DeleteProductUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.GetProductsUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.UpdateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val deleteProductUseCase: DeleteProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            loadCategories()
            loadProducts()
        }
    }

    private suspend fun loadCategories() {
        when (val result = getCategoriesUseCase()) {
            is ApiResult.Success -> {
                _uiState.update { it.copy(categories = result.data) }
            }
            else -> {}
        }
    }

    fun loadProducts(refresh: Boolean = false, isSearch: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(currentPage = 1, errorMessage = null) }
            }

            if (_uiState.value.products.isEmpty() && !isSearch) {
                _uiState.update { it.copy(isLoading = true) }
            }

            val result = getProductsUseCase(
                search = _uiState.value.searchQuery,
                categoryId = _uiState.value.selectedCategoryId,
                page = _uiState.value.currentPage
            )

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        products = if (refresh) result.data.products else {
                            state.products + result.data.products
                        },
                        totalPages = result.data.meta.totalPages,
                        isLastPage = state.currentPage >= result.data.meta.totalPages
                    )
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, currentPage = 1) }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadProducts(refresh = true, isSearch = true)
        }
    }

    fun onCategorySelected(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, currentPage = 1) }
        loadProducts(refresh = true)
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (!currentState.isLastPage && !currentState.isLoadingMore) {
            _uiState.update { it.copy(currentPage = it.currentPage + 1, isLoadingMore = true) }
            loadProducts()
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            val result = deleteProductUseCase(id)
            when (result) {
                is ApiResult.Success -> {
                    loadProducts(refresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
                else -> {}
            }
        }
    }

    fun openRestockDialog(product: Product) {
        _uiState.update { it.copy(restockProductTarget = product) }
    }

    fun closeRestockDialog() {
        _uiState.update { it.copy(restockProductTarget = null) }
    }

    fun restockProduct(product: Product, additionalStock: Int) {
        viewModelScope.launch {
            if (additionalStock <= 0) return@launch

            val newStock = product.stock + additionalStock
            val updatedProduct = product.copy(stock = newStock)

            // Optimistic UI update
            _uiState.update { state ->
                val updatedList = state.products.map { p ->
                    if (p.id == product.id) updatedProduct else p
                }
                state.copy(products = updatedList, restockProductTarget = null)
            }

            val result = updateProductUseCase(id = product.id, product = updatedProduct)
            if (result is ApiResult.Error) {
                _uiState.update { it.copy(errorMessage = "Gagal memperbarui stok: ${result.message}") }
            }
        }
    }
}