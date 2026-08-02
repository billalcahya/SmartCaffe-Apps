package com.smartcaffe.smartcaffe.feature.product.domain.model

import com.smartcaffe.smartcaffe.feature.product.data.dto.RecipeItemDto

data class RecipeItem(
    val id: String = "",
    val productId: String = "",
    val rawMaterialId: String = "",
    val rawMaterialName: String = "",
    val unit: String = "",
    val amount: Double = 0.0
)

fun RecipeItemDto.toDomain(): RecipeItem = RecipeItem(
    id = id ?: "",
    productId = productId ?: "",
    rawMaterialId = rawMaterialId ?: "",
    rawMaterialName = rawMaterialName ?: "Bahan Baku",
    unit = unit ?: "gram",
    amount = amount ?: 0.0
)
