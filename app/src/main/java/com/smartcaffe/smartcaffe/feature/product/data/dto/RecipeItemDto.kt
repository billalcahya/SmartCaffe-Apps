package com.smartcaffe.smartcaffe.feature.product.data.dto

import com.google.gson.annotations.SerializedName

data class RecipeItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("product_id") val productId: String? = null,
    @SerializedName("raw_material_id") val rawMaterialId: String? = null,
    @SerializedName("raw_material_name") val rawMaterialName: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName(value = "amount", alternate = ["quantity"]) val amount: Double? = null
)

data class RecipeRequestItemDto(
    @SerializedName("raw_material_id") val rawMaterialId: String,
    @SerializedName("amount") val amount: Double
)

data class SaveRecipeRequestDto(
    @SerializedName("items") val items: List<RecipeRequestItemDto>
)
