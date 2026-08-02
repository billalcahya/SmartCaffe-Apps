package com.smartcaffe.smartcaffe.feature.inventory.domain.model

import com.smartcaffe.smartcaffe.feature.inventory.data.dto.RawMaterialDto

data class RawMaterial(
    val id: String = "",
    val name: String = "",
    val unit: String = "gram",
    val quantity: Double = 0.0,
    val minStock: Double = 0.0,
    val isLowStock: Boolean = false,
    val updatedAt: String? = null
) {
    val stockStatus: StockStatus get() = when {
        quantity <= 0 -> StockStatus.OUT_OF_STOCK
        quantity <= minStock -> StockStatus.CRITICAL
        quantity <= minStock * 2 -> StockStatus.LOW
        else -> StockStatus.NORMAL
    }
}

fun RawMaterialDto.toDomain(): RawMaterial = RawMaterial(
    id = id ?: "",
    name = name ?: "",
    unit = unit ?: "gram",
    quantity = quantity ?: 0.0,
    minStock = minStock ?: 0.0,
    isLowStock = isLowStock ?: (quantity != null && minStock != null && quantity <= minStock),
    updatedAt = updatedAt
)
