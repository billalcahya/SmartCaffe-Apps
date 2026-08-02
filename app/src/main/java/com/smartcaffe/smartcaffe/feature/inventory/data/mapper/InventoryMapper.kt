package com.smartcaffe.smartcaffe.feature.inventory.data.mapper

import com.smartcaffe.smartcaffe.feature.inventory.data.dto.InventoryDto
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory

fun InventoryDto.toDomain(): Inventory = Inventory(
    id = id ?: "",
    productId = productId ?: "",
    productName = productName ?: "Produk",
    category = category ?: "Umum",
    imageUrl = imageUrl,
    currentStock = currentStock ?: 0,
    minStock = minStock ?: 0,
    maxStock = maxStock ?: 100,
    isLowStock = isLowStock,
    lastUpdated = lastUpdated
)