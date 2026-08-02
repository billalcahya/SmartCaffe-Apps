package com.smartcaffe.smartcaffe.feature.product.presentation.form

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.GetCategoriesUseCase
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import com.smartcaffe.smartcaffe.feature.product.data.dto.RecipeRequestItemDto
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.model.RecipeItem
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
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
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val productRepository: ProductRepository,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductFormUiState())
    val uiState: StateFlow<ProductFormUiState> = _uiState.asStateFlow()

    fun loadProduct(id: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Fetch dynamic categories
            val categoriesResult = getCategoriesUseCase()
            val categories = if (categoriesResult is ApiResult.Success) {
                categoriesResult.data
            } else {
                emptyList()
            }

            // Fetch available raw materials for recipe composition
            val rawMaterialsResult = inventoryRepository.getRawMaterials()
            val availableRawMaterials = if (rawMaterialsResult is ApiResult.Success) {
                rawMaterialsResult.data
            } else {
                emptyList()
            }

            if (id.isNullOrBlank()) {
                // Mode tambah
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = categories,
                        availableRawMaterials = availableRawMaterials
                    )
                }
            } else {
                // Mode edit - fetch product & recipe
                val productResult = getProductByIdUseCase(id)
                val recipeResult = productRepository.getProductRecipe(id)
                val recipeItems = if (recipeResult is ApiResult.Success) recipeResult.data else emptyList()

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
                                categories = categories,
                                availableRawMaterials = availableRawMaterials,
                                recipeItems = recipeItems
                            )
                        }
                        is ApiResult.Error -> state.copy(
                            isLoading = false,
                            errorMessage = productResult.message,
                            categories = categories,
                            availableRawMaterials = availableRawMaterials
                        )
                        else -> state.copy(
                            isLoading = false,
                            categories = categories,
                            availableRawMaterials = availableRawMaterials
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

    // Recipe Dialog Management
    fun showAddRecipeDialog() {
        _uiState.update { it.copy(
            showAddRecipeDialog = true,
            selectedRawMaterialId = "",
            recipeAmount = ""
        ) }
    }

    fun hideAddRecipeDialog() {
        _uiState.update { it.copy(showAddRecipeDialog = false) }
    }

    fun onRawMaterialSelected(rawMaterialId: String) {
        _uiState.update { it.copy(selectedRawMaterialId = rawMaterialId) }
    }

    fun onRecipeAmountChanged(amount: String) {
        _uiState.update { it.copy(recipeAmount = amount) }
    }

    fun addRecipeItem() {
        val state = _uiState.value
        val rawMaterial = state.availableRawMaterials.find { it.id == state.selectedRawMaterialId }
        if (rawMaterial == null) {
            _uiState.update { it.copy(errorMessage = "Pilih bahan baku terlebih dahulu") }
            return
        }
        val amount = state.recipeAmount.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Jumlah takaran harus lebih dari 0") }
            return
        }

        val newItem = RecipeItem(
            id = "",
            productId = state.product?.id ?: "",
            rawMaterialId = rawMaterial.id,
            rawMaterialName = rawMaterial.name,
            unit = rawMaterial.unit,
            amount = amount
        )

        // Filter out duplicate raw material if already added
        val updatedList = state.recipeItems.filterNot { it.rawMaterialId == rawMaterial.id } + newItem
        _uiState.update { it.copy(
            recipeItems = updatedList,
            showAddRecipeDialog = false,
            selectedRawMaterialId = "",
            recipeAmount = ""
        ) }
    }

    fun removeRecipeItem(item: RecipeItem) {
        _uiState.update { state ->
            state.copy(recipeItems = state.recipeItems.filterNot { it.rawMaterialId == item.rawMaterialId })
        }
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
                createProductUseCase(product = product, imageUri = state.imageUri)
            } else {
                updateProductUseCase(id = state.product.id, product = product, imageUri = state.imageUri)
            }

            when (result) {
                is ApiResult.Success -> {
                    val savedProduct = result.data
                    // Save BOM Recipe if items are present
                    if (state.recipeItems.isNotEmpty()) {
                        val recipeDtos = state.recipeItems.map {
                            RecipeRequestItemDto(rawMaterialId = it.rawMaterialId, amount = it.amount)
                        }
                        productRepository.saveProductRecipe(savedProduct.id, recipeDtos)
                    }
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            saveSuccess = true
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }
}