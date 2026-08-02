package com.smartcaffe.smartcaffe.feature.inventory.domain.model

data class Inventory(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val category: String = "",
    val imageUrl: String? = null,
    val currentStock: Int = 0,
    val minStock: Int = 0,
    val maxStock: Int = 100,
    val isLowStock: Boolean? = null,
    val lastUpdated: String? = null
) {
    val stockStatus: StockStatus get() = when {
        currentStock <= 0 -> StockStatus.OUT_OF_STOCK
        currentStock <= minStock -> StockStatus.CRITICAL
        currentStock <= minStock * 2 -> StockStatus.LOW
        else -> StockStatus.NORMAL
    }
}

enum class StockStatus {
    NORMAL,      // Stok normal
    LOW,         // Stok rendah
    CRITICAL,    // Stok kritis (<= minStock)
    OUT_OF_STOCK // Habis (<= 0)
}

data class PaginationMeta(
    val total: Int = 0,
    val perPage: Int = 20,
    val page: Int = 1,
    val totalPages: Int = 1
)

data class InventoryListResult(
    val inventories: List<Inventory> = emptyList(),
    val meta: PaginationMeta = PaginationMeta()
)