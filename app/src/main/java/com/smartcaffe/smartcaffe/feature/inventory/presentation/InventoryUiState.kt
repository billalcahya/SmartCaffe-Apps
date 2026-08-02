package com.smartcaffe.smartcaffe.feature.inventory.presentation

import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.StockStatus

enum class InventoryTab {
    PRODUCT_STOCK,
    RAW_MATERIAL
}

data class InventoryUiState(
    val selectedTab: InventoryTab = InventoryTab.PRODUCT_STOCK,
    val isLoading: Boolean = false,
    val inventories: List<Inventory> = emptyList(),
    val rawMaterials: List<RawMaterial> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val filterStatus: String? = null,  // null/"all", "normal", "low", "critical", "out_of_stock"
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,

    // Dialog state for Product Stock Adjustment
    val showAdjustDialog: Boolean = false,
    val selectedInventory: Inventory? = null,
    val adjustmentValue: String = "",
    val adjustmentReason: String = "Stok opname",
    val adjustmentNote: String = "",
    val isSavingAdjustment: Boolean = false,
    val adjustmentReasonOptions: List<String> = listOf(
        "Stok opname",
        "Penerimaan barang",
        "Penjualan",
        "Retur",
        "Damage/Rusak",
        "Lainnya"
    ),

    // Dialog state for Raw Material CRUD & Adjustment
    val showRawMaterialDialog: Boolean = false,
    val isEditRawMaterial: Boolean = false,
    val selectedRawMaterial: RawMaterial? = null,
    val rawMaterialName: String = "",
    val rawMaterialUnit: String = "gram",
    val rawMaterialQuantity: String = "",
    val rawMaterialMinStock: String = "",
    val isSavingRawMaterial: Boolean = false
) {
    val filteredInventories: List<Inventory>
        get() {
            var result = inventories
            if (searchQuery.isNotBlank()) {
                result = result.filter {
                    it.productName.contains(searchQuery, ignoreCase = true) ||
                            it.category.contains(searchQuery, ignoreCase = true)
                }
            }
            if (!filterStatus.isNullOrBlank() && filterStatus != "all") {
                result = result.filter {
                    when (filterStatus.lowercase()) {
                        "normal" -> it.stockStatus == StockStatus.NORMAL
                        "low" -> it.stockStatus == StockStatus.LOW
                        "critical" -> it.stockStatus == StockStatus.CRITICAL
                        "out_of_stock" -> it.stockStatus == StockStatus.OUT_OF_STOCK
                        else -> true
                    }
                }
            }
            return result
        }

    val filteredRawMaterials: List<RawMaterial>
        get() {
            var result = rawMaterials
            if (searchQuery.isNotBlank()) {
                result = result.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            it.unit.contains(searchQuery, ignoreCase = true)
                }
            }
            if (!filterStatus.isNullOrBlank() && filterStatus != "all") {
                result = result.filter {
                    when (filterStatus.lowercase()) {
                        "normal" -> it.stockStatus == StockStatus.NORMAL
                        "low" -> it.stockStatus == StockStatus.LOW
                        "critical" -> it.stockStatus == StockStatus.CRITICAL
                        "out_of_stock" -> it.stockStatus == StockStatus.OUT_OF_STOCK
                        else -> true
                    }
                }
            }
            return result
        }

    val totalItems: Int get() = if (selectedTab == InventoryTab.PRODUCT_STOCK) inventories.size else rawMaterials.size
    val lowStockCount: Int get() = if (selectedTab == InventoryTab.PRODUCT_STOCK) {
        inventories.count { it.stockStatus == StockStatus.LOW || it.stockStatus == StockStatus.CRITICAL }
    } else {
        rawMaterials.count { it.stockStatus == StockStatus.LOW || it.stockStatus == StockStatus.CRITICAL }
    }
    val outOfStockCount: Int get() = if (selectedTab == InventoryTab.PRODUCT_STOCK) {
        inventories.count { it.stockStatus == StockStatus.OUT_OF_STOCK }
    } else {
        rawMaterials.count { it.stockStatus == StockStatus.OUT_OF_STOCK }
    }
}