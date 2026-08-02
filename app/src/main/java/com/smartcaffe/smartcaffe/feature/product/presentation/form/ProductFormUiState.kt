package com.smartcaffe.smartcaffe.feature.product.presentation.form

import android.net.Uri
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.model.RecipeItem

data class ProductFormUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val product: Product? = null,
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,

    // Form fields
    val name: String = "",
    val categoryId: String? = null,
    val categoryName: String = "",
    val price: String = "",
    val description: String = "",
    val stock: String = "0",
    val imageUri: Uri? = null,

    // BOM Recipe fields
    val recipeItems: List<RecipeItem> = emptyList(),
    val availableRawMaterials: List<RawMaterial> = emptyList(),
    val showAddRecipeDialog: Boolean = false,
    val selectedRawMaterialId: String = "",
    val recipeAmount: String = ""
)