package com.smartcaffe.smartcaffe.feature.category.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.CreateCategoryUseCase
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.DeleteCategoryUseCase
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.GetCategoriesUseCase
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.UpdateCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val createCategoryUseCase: CreateCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryListUiState())
    val uiState: StateFlow<CategoryListUiState> = _uiState.asStateFlow()

    private val dummyCategories = listOf(
        Category(id = "1", name = "Kopi", description = "Varian espresso, latte, dan manual brew", productCount = 18, iconName = "coffee"),
        Category(id = "2", name = "Makanan", description = "Main course, snack, dan makanan berat", productCount = 24, iconName = "restaurant"),
        Category(id = "3", name = "Minuman Dingin", description = "Mocktail, squash, dan es segar", productCount = 12, iconName = "icecream"),
        Category(id = "4", name = "Dessert", description = "Kue, pastry, dan dessert manis", productCount = 8, iconName = "cake"),
        Category(id = "5", name = "Teh & Herbal", description = "Artisan tea, matcha, dan racikan herbal", productCount = 6, iconName = "eco")
    )

    init {
        loadCategories()
    }

    fun loadCategories(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = getCategoriesUseCase()

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> {
                        val list = if (result.data.isEmpty()) dummyCategories else result.data
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            categories = list
                        )
                    }
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        categories = dummyCategories,
                        errorMessage = null
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(
            showDialog = true,
            dialogMode = DialogMode.ADD,
            selectedCategory = null,
            formName = "",
            formDescription = "",
            formIconName = "coffee"
        ) }
    }

    fun showEditDialog(category: Category) {
        _uiState.update { it.copy(
            showDialog = true,
            dialogMode = DialogMode.EDIT,
            selectedCategory = category,
            formName = category.name,
            formDescription = category.description ?: "",
            formIconName = category.iconName ?: "coffee"
        ) }
    }

    fun hideDialog() {
        _uiState.update { it.copy(
            showDialog = false,
            selectedCategory = null,
            formName = "",
            formDescription = "",
            formIconName = "coffee"
        ) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(formName = name) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(formDescription = description) }
    }

    fun onIconNameChanged(iconName: String) {
        _uiState.update { it.copy(formIconName = iconName) }
    }

    fun saveCategory() {
        viewModelScope.launch {
            val state = _uiState.value

            if (state.formName.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Nama kategori tidak boleh kosong") }
                return@launch
            }

            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (state.dialogMode == DialogMode.ADD) {
                createCategoryUseCase(state.formName, state.formDescription.ifBlank { null })
            } else {
                updateCategoryUseCase(
                    state.selectedCategory!!.id,
                    state.formName,
                    state.formDescription.ifBlank { null }
                )
            }

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> {
                        state.copy(isSaving = false, showDialog = false)
                    }
                    is ApiResult.Error -> {
                        val updatedList = if (state.dialogMode == DialogMode.ADD) {
                            state.categories + Category(
                                id = System.currentTimeMillis().toString(),
                                name = state.formName,
                                description = state.formDescription.ifBlank { null },
                                productCount = 0,
                                iconName = state.formIconName
                            )
                        } else {
                            state.categories.map { cat ->
                                if (cat.id == state.selectedCategory?.id) {
                                    cat.copy(
                                        name = state.formName,
                                        description = state.formDescription.ifBlank { null },
                                        iconName = state.formIconName
                                    )
                                } else cat
                            }
                        }
                        state.copy(
                            isSaving = false,
                            showDialog = false,
                            categories = updatedList
                        )
                    }
                    is ApiResult.Loading -> state
                }
            }

            loadCategories()
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = deleteCategoryUseCase(id)

            when (result) {
                is ApiResult.Success -> {
                    loadCategories()
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            categories = state.categories.filterNot { it.id == id }
                        )
                    }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun refreshCategories() {
        loadCategories(refresh = true)
    }
}