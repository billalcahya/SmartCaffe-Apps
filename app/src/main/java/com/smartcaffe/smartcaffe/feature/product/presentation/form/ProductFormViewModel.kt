package com.smartcaffe.smartcaffe.feature.product.presentation.form

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.GetCategoriesUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.CreateProductUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.GetProductByIdUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.UpdateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val createProductUseCase: CreateProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductFormUiState())
    val uiState: StateFlow<ProductFormUiState> = _uiState.asStateFlow()

    fun loadProduct(id: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Fetch dynamic categories from API
            val categoriesResult = getCategoriesUseCase()
            val categories = if (categoriesResult is ApiResult.Success) {
                categoriesResult.data
            } else {
                emptyList()
            }

            if (id.isNullOrBlank()) {
                // Mode tambah
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = categories
                    )
                }
            } else {
                // Mode edit
                val productResult = getProductByIdUseCase(id)
                _uiState.update { state ->
                    when (productResult) {
                        is ApiResult.Success -> {
                            val product = productResult.data
                            val matchedCatName = categories.find { it.id == product.categoryId }?.name
                                ?: product.categoryName

                            state.copy(
                                isLoading = false,
                                product = product,
                                name = product.name,
                                categoryId = product.categoryId,
                                categoryName = matchedCatName,
                                price = product.price.toInt().toString(),
                                stock = product.stock.toString(),
                                description = product.description ?: "",
                                categories = categories
                            )
                        }
                        is ApiResult.Error -> state.copy(
                            isLoading = false,
                            errorMessage = productResult.message,
                            categories = categories
                        )
                        else -> state.copy(
                            isLoading = false,
                            categories = categories
                        )
                    }
                }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onCategorySelected(categoryId: String) {
        val categoryName = _uiState.value.categories.find { it.id == categoryId }?.name ?: ""
        _uiState.update { it.copy(categoryId = categoryId, categoryName = categoryName) }
    }

    fun onPriceChanged(price: String) {
        _uiState.update { it.copy(price = price) }
    }

    fun onStockChanged(stock: String) {
        _uiState.update { it.copy(stock = stock) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onImageSelected(uri: Uri) {
        _uiState.update { it.copy(imageUri = uri) }
    }

    fun saveProduct() {
        viewModelScope.launch {
            val state = _uiState.value

            // Validation
            if (state.name.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Nama produk tidak boleh kosong") }
                return@launch
            }
            if (state.categoryId.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Kategori harus dipilih") }
                return@launch
            }
            if (state.price.toDoubleOrNull() ?: 0.0 <= 0) {
                _uiState.update { it.copy(errorMessage = "Harga harus lebih dari 0") }
                return@launch
            }

            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val product = Product(
                id = state.product?.id ?: "",
                name = state.name,
                categoryId = state.categoryId,
                categoryName = state.categoryName,
                price = state.price.toDoubleOrNull() ?: 0.0,
                stock = state.stock.toIntOrNull() ?: 0,
                description = state.description.ifBlank { null },
                imageUrl = state.product?.imageUrl
            )

            val result = if (state.product == null) {
                // Create
                createProductUseCase(product = product, imageUri = state.imageUri)
            } else {
                // Update
                updateProductUseCase(id = state.product.id, product = product, imageUri = state.imageUri)
            }

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isSaving = false,
                        saveSuccess = true
                    )
                    is ApiResult.Error -> state.copy(
                        isSaving = false,
                        errorMessage = result.message
                    )
                    else -> state
                }
            }
        }
    }
}